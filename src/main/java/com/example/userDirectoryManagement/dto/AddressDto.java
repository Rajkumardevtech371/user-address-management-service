package com.example.userDirectoryManagement.dto;

public record AddressDto(Long id, String line1, String city, String state, String country, String postalCode, Boolean primaryAddress) {}
