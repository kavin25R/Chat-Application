package com.kavin.chatApplication.service;

public record RefreshRotationResult(
        RotationStatus status,
        String accessToken,
        String refreshToken,
        long expiresIn
) {
    public enum RotationStatus{
        SUCCESS,
        INVALID,
        REUSE_DETECTED
    }
    public static RefreshRotationResult invalid(){
        return new RefreshRotationResult(RotationStatus.INVALID,
        null,null,0);
    }
    public static RefreshRotationResult reuseDetected(){
        return new RefreshRotationResult(RotationStatus.REUSE_DETECTED,
                null,null,0);
    }
}
