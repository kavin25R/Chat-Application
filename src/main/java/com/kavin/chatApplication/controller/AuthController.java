package com.kavin.chatApplication.controller;

import com.kavin.chatApplication.dto.LoginRequestDto;
import com.kavin.chatApplication.dto.LoginResponseDto;
import com.kavin.chatApplication.dto.RegisterRequestDto;
import com.kavin.chatApplication.dto.RegisterResponceDto;
import com.kavin.chatApplication.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService=authService;
    }
    @PostMapping("/register")
    public ResponseEntity<RegisterResponceDto> register(@Valid @RequestBody RegisterRequestDto request){
        RegisterResponceDto response=authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
