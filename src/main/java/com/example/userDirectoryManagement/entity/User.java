package com.example.userDirectoryManagement.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.*;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String username;

    @Column(nullable=false)
    private String fullName;

    @Column(nullable=false, unique=true)
    private String email;

    @Column(nullable=false)
    private Boolean active = true;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public void addAddress(Address a){
        addresses.add(a);
        a.setUser(this);
    }
    public void removeAddress(Address a){
        addresses.remove(a);
        a.setUser(null);
    }
}
