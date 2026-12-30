package com.kavin.chatApplication.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class RefreshTokenHashService {
    public byte[] hash(String token){
        try{
            MessageDigest digest=MessageDigest.getInstance("SHA-256");
            return digest.digest(token.getBytes(StandardCharsets.UTF_8));
        }
        catch (NoSuchAlgorithmException exception){
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable"
            );
        }
    }
}
