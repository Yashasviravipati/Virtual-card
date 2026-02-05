package com.demo.vcp.auth.dto;

public record AuthResponse(
    String accessToken,
    String role
) {}
