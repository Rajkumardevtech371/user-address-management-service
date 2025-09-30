package com.example.userDirectoryManagement.controller;

import com.example.userDirectoryManagement.dto.AddressDto;
import com.example.userDirectoryManagement.dto.ImportReportDto;
import com.example.userDirectoryManagement.dto.UserDto;
import com.example.userDirectoryManagement.service.CsvImportService;
import com.example.userDirectoryManagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final CsvImportService csvImportService;

    public UserController(UserService userService, CsvImportService csvImportService){
        this.userService = userService;
        this.csvImportService = csvImportService;
    }

    @GetMapping
    public Page<UserDto> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return userService.search(username, email, active, pageable);
    }

    @PostMapping
    public UserDto create(@Valid @RequestBody UserDto dto) {
        return userService.create(dto, "system");
    }

    @PutMapping("/{id}")
    public UserDto update(@PathVariable Long id, @Valid @RequestBody UserDto dto) {
        return userService.update(id, dto, "system");
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.delete(id, "system");
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportReportDto importCsv(@RequestPart("file") MultipartFile file) throws IOException {
        return csvImportService.importCsv(file.getInputStream());
    }

    @PostMapping("/{userId}/addresses")
    public UserDto addAddress(@PathVariable Long userId, @Valid @RequestBody AddressDto dto) {
        return userService.addAddress(userId, dto, "system");
    }

    @PutMapping("/{userId}/addresses/{addressId}")
    public UserDto updateAddress(@PathVariable Long userId, @PathVariable Long addressId, @Valid @RequestBody AddressDto dto) {
        return userService.updateAddress(userId, addressId, dto, "system");
    }

    @DeleteMapping("/{userId}/addresses/{addressId}")
    public UserDto removeAddress(@PathVariable Long userId, @PathVariable Long addressId) {
        return userService.removeAddress(userId, addressId, "system");
    }
}