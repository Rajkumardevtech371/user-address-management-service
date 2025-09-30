package com.example.userDirectoryManagement.dto;

import java.time.Instant;

public record AuditLogDto(
        Long id,
        Instant createdAt,
        String actor,
        String action,
        String details
) {}
