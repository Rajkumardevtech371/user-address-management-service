package com.example.userDirectoryManagement.service;


import com.example.userDirectoryManagement.dto.*;
import com.example.userDirectoryManagement.entity.Address;
import com.example.userDirectoryManagement.entity.AuditLog;
import com.example.userDirectoryManagement.entity.User;
import com.example.userDirectoryManagement.repository.*;
import org.apache.commons.csv.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
public class CsvImportService {

    private final UserRepository userRepo;
    private final AuditLogRepository auditRepo;
    private final UserService userService;

    public CsvImportService(UserRepository userRepo, AuditLogRepository auditRepo, UserService userService){
        this.userRepo = userRepo;
        this.auditRepo = auditRepo;
        this.userService = userService;
    }

    /** Import users from CSV stream */
    @Transactional
    public ImportReportDto importCsv(InputStream in) throws IOException {
        var parser = CSVParser.parse(in, StandardCharsets.UTF_8,
                CSVFormat.DEFAULT.withFirstRecordAsHeader());

        List<String> errors = new ArrayList<>();
        List<User> toSave = new ArrayList<>();
        int rowNum = 1;

        for (CSVRecord r : parser) {
            rowNum++;
            String username = r.get("username").trim();
            String fullName = r.get("fullName").trim();
            String email = r.get("email").trim();

            if (username.isEmpty() || email.isEmpty()) {
                errors.add("row " + rowNum + ": username and email required");
                continue;
            }

            if (userRepo.existsByEmail(email)) {
                errors.add("row " + rowNum + ": email already exists: " + email);
                continue;
            }

            User u = new User();
            u.setUsername(username);
            u.setFullName(fullName);
            u.setEmail(email);
            u.setActive(true);

            // Optional address columns
            String aLine1 = r.isMapped("address_line1") ? r.get("address_line1").trim() : "";
            if (!aLine1.isEmpty()) {
                Address a = new Address();
                a.setLine1(aLine1);
                a.setCity(r.isMapped("city") ? r.get("city").trim() : "");
                a.setCountry(r.isMapped("country") ? r.get("country").trim() : "");
                a.setPostalCode(r.isMapped("postalCode") ? r.get("postalCode").trim() : "");
                u.addAddress(a);
            }

            toSave.add(u);
        }

        var saved = userRepo.saveAll(toSave);
        saved.forEach(s -> auditRepo.save(
                new AuditLog(null, Instant.now(), "system", "CSV_IMPORT",
                        "Imported user id=" + s.getId())
        ));

        return new ImportReportDto(saved.size(), errors);
    }
}
