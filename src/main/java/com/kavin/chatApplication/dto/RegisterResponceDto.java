package com.kavin.chatApplication.dto;

import java.util.UUID;

public record RegisterResponceDto(
        UUID publicId,
        String username,
        String email,
        String phone,
        String message
) {}
