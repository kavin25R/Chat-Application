package com.kavin.chatApplication.Configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;
@Component
public class AuthCookieService {
    public static final String REFRESH_COOKIE = "refresh_token";

    private static final String COOKIE_PATH = "/api/v1/auth";

    private final boolean secure;
    private final String sameSite;
    private final long refreshTtlDays;

    public AuthCookieService(
            @Value("${app.cookie.secure:true}") boolean secure,
            @Value("${app.cookie.same-site:Lax}") String sameSite,
            @Value("${app.jwt.refresh-token-ttl-days:7}")
            long refreshTtlDays
    ) {
        if (!sameSite.equals("Lax")
                && !sameSite.equals("Strict")
                && !sameSite.equals("None")) {
            throw new IllegalArgumentException(
                    "Invalid SameSite cookie configuration"
            );
        }

        if ("None".equals(sameSite) && !secure) {
            throw new IllegalArgumentException(
                    "SameSite=None requires Secure=true"
            );
        }

        this.secure = secure;
        this.sameSite = sameSite;
        this.refreshTtlDays = refreshTtlDays;
    }

    public ResponseCookie createRefreshCookie(String token) {
        return ResponseCookie.from(REFRESH_COOKIE, token)
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path(COOKIE_PATH)
                .maxAge(Duration.ofDays(refreshTtlDays))
                .build();
    }

    public ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite(sameSite)
                .path(COOKIE_PATH)
                .maxAge(Duration.ZERO)
                .build();
    }
}
