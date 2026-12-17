package com.example.employeemanagement.dto;

public record LoginResponse(String tokenType, String accessToken, long expiresInMs) {
}
