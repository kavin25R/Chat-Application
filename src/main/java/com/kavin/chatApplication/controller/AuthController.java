package com.kavin.chatApplication.controller;

import com.kavin.chatApplication.Configuration.AuthCookieService;
import com.kavin.chatApplication.dto.*;
import com.kavin.chatApplication.entity.Users;
import com.kavin.chatApplication.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final JwtService jwtService;
    private final LoginSessionService loginSessionService;
    private final RefreshTokenService refreshTokenService;
    private final AuthCookieService cookieService;

    public AuthController(
            AuthService authService,
            JwtService jwtService,
            LoginSessionService loginSessionService,
            RefreshTokenService refreshTokenService,
            AuthCookieService cookieService
    ) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.loginSessionService = loginSessionService;
        this.refreshTokenService = refreshTokenService;
        this.cookieService = cookieService;
    }
    @PostMapping("/register")
    public ResponseEntity<RegisterResponceDto> register(@Valid @RequestBody RegisterRequestDto request){
        RegisterResponceDto response=authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequestDto loginRequest,
            HttpServletRequest request,
            @RequestHeader(
                    value = "X-Device-Name",
                    defaultValue = "Unknown device"
            ) String deviceName
    ) {
        // Your existing credential validation.
        Users user = authService.authenticate(loginRequest);

        var sessionResult = loginSessionService.createSession(
                user,
                deviceName,
                request.getHeader("User-Agent"),
                request.getRemoteAddr()
        );

        String accessToken = jwtService.generateToken(
                user.getPublicId().toString()
        );

        AuthResponse response = new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds()
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        cookieService.createRefreshCookie(
                                sessionResult.rawRefreshToken()
                        ).toString()
                )
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            @CookieValue(
                    name = AuthCookieService.REFRESH_COOKIE,
                    required = false
            ) String rawRefreshToken
    ) {
        RefreshRotationResult result =
                refreshTokenService.rotate(rawRefreshToken);

        if (result.status()
                != RefreshRotationResult.RotationStatus.SUCCESS) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .header(
                            HttpHeaders.SET_COOKIE,
                            cookieService.clearRefreshCookie().toString()
                    )
                    .body(Map.of(
                            "message",
                            "Refresh token is invalid or expired"
                    ));
        }

        AuthResponse response = new AuthResponse(
                result.accessToken(),
                "Bearer",
                result.expiresIn()
        );

        // Set-Cookie replaces the previous refresh cookie.
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        cookieService.createRefreshCookie(
                                result.refreshToken()
                        ).toString()
                )
                .body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = AuthCookieService.REFRESH_COOKIE,
                    required = false
            ) String rawRefreshToken
    ) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenService.revoke(rawRefreshToken);
        }

        return ResponseEntity.noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        cookieService.clearRefreshCookie().toString()
                )
                .build();
    }
}
