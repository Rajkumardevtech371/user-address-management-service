package com.example.userDirectoryManagement.service;

import com.example.userDirectoryManagement.dto.*;
import com.example.userDirectoryManagement.entity.*;
import com.example.userDirectoryManagement.repository.*;
import com.example.userDirectoryManagement.specifications.UserSpecifications;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.*;

@Service
public class UserService {
    private final UserRepository userRepo;
    private final AuditLogRepository auditRepo;

    public UserService(UserRepository userRepo, AuditLogRepository auditRepo){
        this.userRepo = userRepo;
        this.auditRepo = auditRepo;
    }

    public Page<UserDto> search(String username, String email, Boolean active, Pageable pageable){
        Specification<User> spec = Specification.where(UserSpecifications.hasUsername(username))
                .and(UserSpecifications.hasEmail(email))
                .and(UserSpecifications.isActive(active));
        return userRepo.findAll(spec, pageable).map(this::toDto);
    }

    @Transactional
    public UserDto create(UserDto dto, String actor){
        if (dto.email() == null) throw new IllegalArgumentException("email required");
        if (userRepo.existsByEmail(dto.email())) throw new IllegalArgumentException("email exists");
        User u = new User();
        u.setUsername(dto.username());
        u.setFullName(dto.fullName());
        u.setEmail(dto.email());
        // addresses mapping
        if (dto.addresses() != null) {
            dto.addresses().forEach(ad -> {
                Address a = new Address();
                a.setLine1(ad.line1());
                a.setCity(ad.city());
                a.setCountry(ad.country());
                a.setPostalCode(ad.postalCode());
                a.setPrimaryAddress(Boolean.TRUE.equals(ad.primaryAddress()));
                u.addAddress(a);
            });
        }
        User saved = userRepo.save(u);
        auditRepo.save(createAudit(actor, "USER_CREATE", "Created user id=" + saved.getId()));
        return toDto(saved);
    }

    private AuditLog createAudit(String actor, String action, String details){
        AuditLog a = new AuditLog();
        a.setActor(actor);
        a.setAction(action);
        a.setDetails(details);
        return a;
    }

    private UserDto toDto(User u){
        var addrs = u.getAddresses().stream()
                .map(a -> new AddressDto(a.getId(), a.getLine1(), a.getCity(), a.getState(), a.getCountry(), a.getPostalCode(), a.getPrimaryAddress()))
                .collect(Collectors.toList());
        return new UserDto(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getActive(), addrs);
    }

    @Transactional
    public UserDto update(Long id, UserDto dto, String actor) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        u.setUsername(dto.username());
        u.setFullName(dto.fullName());
        u.setEmail(dto.email());
        u.setActive(dto.active() != null ? dto.active() : u.getActive());
        u.setUpdatedAt(java.time.Instant.now());

        User saved = userRepo.save(u);
        auditRepo.save(createAudit(actor, "USER_UPDATE", "Updated user id=" + saved.getId()));
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id, String actor) {
        if (!userRepo.existsById(id)) throw new IllegalArgumentException("User not found: " + id);
        userRepo.deleteById(id);
        auditRepo.save(createAudit(actor, "USER_DELETE", "Deleted user id=" + id));
    }

    @Transactional
    public UserDto addAddress(Long userId, AddressDto dto, String actor) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Address a = new Address();
        a.setLine1(dto.line1());
        a.setCity(dto.city());
        a.setState(dto.state());
        a.setCountry(dto.country());
        a.setPostalCode(dto.postalCode());
        a.setPrimaryAddress(Boolean.TRUE.equals(dto.primaryAddress()));
        user.addAddress(a);

        User saved = userRepo.save(user);
        auditRepo.save(createAudit(actor, "ADDRESS_ADD", "Added address id=" + a.getId() + " to user id=" + userId));
        return toDto(saved);
    }

    @Transactional
    public UserDto updateAddress(Long userId, Long addressId, AddressDto dto, String actor) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Address address = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Address not found: " + addressId));

        address.setLine1(dto.line1());
        address.setCity(dto.city());
        address.setState(dto.state());
        address.setCountry(dto.country());
        address.setPostalCode(dto.postalCode());
        address.setPrimaryAddress(Boolean.TRUE.equals(dto.primaryAddress()));

        User saved = userRepo.save(user);
        auditRepo.save(createAudit(actor, "ADDRESS_UPDATE", "Updated address id=" + addressId));
        return toDto(saved);
    }

    @Transactional
    public UserDto removeAddress(Long userId, Long addressId, String actor) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        Address address = user.getAddresses().stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Address not found: " + addressId));

        user.removeAddress(address);

        User saved = userRepo.save(user);
        auditRepo.save(createAudit(actor, "ADDRESS_DELETE", "Removed address id=" + addressId));
        return toDto(saved);
    }


}

