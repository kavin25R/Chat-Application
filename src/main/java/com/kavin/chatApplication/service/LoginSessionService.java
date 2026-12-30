package com.kavin.chatApplication.service;

import com.kavin.chatApplication.entity.RefreshToken;
import com.kavin.chatApplication.entity.UserSession;
import com.kavin.chatApplication.entity.Users;
import com.kavin.chatApplication.enums.RefreshTokenStatus;
import com.kavin.chatApplication.repository.RefreshTokenRepository;
import com.kavin.chatApplication.repository.UserSessionRepository;
import com.kavin.chatApplication.util.RefreshTokenGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class LoginSessionService {
    private final UserSessionRepository sessionRepository;
    private final RefreshTokenRepository tokenRepository;
    private final RefreshTokenGenerator tokenGenerator;
    private final RefreshTokenHashService hashService;

    private final long refreshTtlDays;
    private final long sessionTtlDays;

    public LoginSessionService(
            UserSessionRepository sessionRepository,
            RefreshTokenRepository tokenRepository,
            RefreshTokenGenerator tokenGenerator,
            RefreshTokenHashService hashService,
            @Value("${app.jwt.refresh-token-ttl-days:7}")
            long refreshTtlDays,
            @Value("${app.jwt.session-ttl-days:30}")
            long sessionTtlDays
    ) {
        this.sessionRepository = sessionRepository;
        this.tokenRepository = tokenRepository;
        this.tokenGenerator = tokenGenerator;
        this.hashService = hashService;
        this.refreshTtlDays = refreshTtlDays;
        this.sessionTtlDays = sessionTtlDays;

        if (refreshTtlDays <= 0 || sessionTtlDays <= 0
                || refreshTtlDays > sessionTtlDays) {
            throw new IllegalArgumentException(
                    "Invalid refresh/session TTL configuration"
            );
        }
    }

    @Transactional
    public LoginSessionResult createSession(
            Users user,
            String deviceName,
            String userAgent,
            String ipAddress
    ) {
        Instant now = Instant.now();

        UUID sessionId = UUID.randomUUID();

        UserSession session = new UserSession();
        session.setSessionId(sessionId);
        session.setUserId(user.getId());
        session.setDeviceName(deviceName);
        session.setUserAgent(userAgent);
        session.setIpAddress(ipAddress);
        session.setCreatedAt(now);
        session.setLastSeenAt(now);
        session.setExpiresAt(
                now.plus(Duration.ofDays(sessionTtlDays))
        );
        session.setRevokedAt(null);

        sessionRepository.saveAndFlush(session);

        String rawRefreshToken = tokenGenerator.generate();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setId(UUID.randomUUID());
        refreshToken.setSessionId(sessionId);
        refreshToken.setTokenHash(
                hashService.hash(rawRefreshToken)
        );
        refreshToken.setStatus(RefreshTokenStatus.ACTIVE);
        refreshToken.setIssuedAt(now);
        refreshToken.setExpiresAt(
                now.plus(Duration.ofDays(refreshTtlDays))
        );

        tokenRepository.save(refreshToken);

        return new LoginSessionResult(
                sessionId,
                rawRefreshToken
        );
    }

    public record LoginSessionResult(
            UUID sessionId,
            String rawRefreshToken
    ) {}
}
