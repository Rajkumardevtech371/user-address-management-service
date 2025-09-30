package com.example.userDirectoryManagement.dto;


import java.util.List;

public record ImportReportDto(
        int importedCount,
        List<String> errors
) {}