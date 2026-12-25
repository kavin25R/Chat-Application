package com.kavin.chatApplication.dto;

import java.util.UUID;

public record LoginResponseDto(
        String accessToken,
        String tokenTye,
        long expiresIn,
        UUID publicId,
        String username
) {
}
