package com.example.userDirectoryManagement.controller;

import com.example.userDirectoryManagement.dto.AddressDto;
import com.example.userDirectoryManagement.dto.ImportReportDto;
import com.example.userDirectoryManagement.dto.UserDto;
import com.example.userDirectoryManagement.service.CsvImportService;
import com.example.userDirectoryManagement.service.UserService;
import com.example.userDirectoryManagement.specifications.AuditSpecifications;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import com.example.userDirectoryManagement.dto.AuditLogDto;
import com.example.userDirectoryManagement.entity.AuditLog;
import com.example.userDirectoryManagement.repository.AuditLogRepository;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit")
public class AuditLogController {

    private final AuditLogRepository auditRepo;

    public AuditLogController(AuditLogRepository auditRepo) {
        this.auditRepo = auditRepo;
    }

    @GetMapping
    public Page<AuditLogDto> list(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        var spec = AuditSpecifications.filter(actor, action, from, to);
        return auditRepo.findAll(spec, pageable)
                .map(this::toDto);
    }

    private AuditLogDto toDto(AuditLog log){
        return new AuditLogDto(
                log.getId(),
                log.getCreatedAt(),
                log.getActor(),
                log.getAction(),
                log.getDetails()
        );
    }

}
