package com.kavin.chatApplication.service;

import com.kavin.chatApplication.entity.RefreshToken;
import com.kavin.chatApplication.entity.UserSession;
import com.kavin.chatApplication.entity.Users;
import com.kavin.chatApplication.enums.AccountStatus;
import com.kavin.chatApplication.enums.RefreshTokenStatus;
import com.kavin.chatApplication.repository.RefreshTokenRepository;
import com.kavin.chatApplication.repository.UserRepository;
import com.kavin.chatApplication.repository.UserSessionRepository;
import com.kavin.chatApplication.util.RefreshTokenGenerator;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository tokenRepository;
    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;

    private final RefreshTokenGenerator tokenGenerator;
    private final RefreshTokenHashService hashService;
    private final JwtService jwtService;
    private final long refreshTokenTtlDays;

    public RefreshTokenService(
            RefreshTokenRepository tokenRepository,
            UserSessionRepository sessionRepository,
            UserRepository userRepository,
            RefreshTokenGenerator tokenGenerator,
            RefreshTokenHashService hashService,
            JwtService jwtService,
            @Value("${app.jwt.refresh-token-ttl-days:7}")
            long refreshTokenTtlDays
    ){
        this.tokenRepository=tokenRepository;
        this.sessionRepository=sessionRepository;
        this.userRepository=userRepository;
        this.tokenGenerator=tokenGenerator;
        this.hashService=hashService;
        this.jwtService=jwtService;
        this.refreshTokenTtlDays=refreshTokenTtlDays;
    }
    @Transactional
    public RefreshRotationResult rotate(String rawToken){
        if(rawToken==null || rawToken.isBlank()){
            return RefreshRotationResult.invalid();
        }

        // 1. Hash the presented token.
        byte[] presentedHash = hashService.hash(rawToken);

// 2. Find its session ID without acquiring a row lock.
        RefreshToken tokenReference = tokenRepository
                .findByTokenHash(presentedHash)
                .orElse(null);

        if (tokenReference == null) {
            return RefreshRotationResult.invalid();
        }

// 3. Lock the session first.
// All refresh operations for this session serialize here.
        UserSession session = sessionRepository
                .findByIdForUpdate(tokenReference.getSessionId())
                .orElse(null);

        if (session == null) {
            return RefreshRotationResult.invalid();
        }

// 4. Now lock and re-read the token.
        RefreshToken oldToken = tokenRepository
                .findByTokenHashForUpdate(presentedHash)
                .orElse(null);

        if (oldToken == null
                || !oldToken.getSessionId().equals(session.getSessionId())) {
            return RefreshRotationResult.invalid();
        }

// 5. A revoked session cannot be refreshed.
        if (session.getRevokedAt() != null) {
            return RefreshRotationResult.invalid();
        }

        // Detect refresh token reuse.
        if (oldToken.getStatus() == RefreshTokenStatus.USED) {

            revokeSession(session);

            return RefreshRotationResult.reuseDetected();
        }

// Reject revoked tokens.
        if (oldToken.getStatus() == RefreshTokenStatus.REVOKED) {
            return RefreshRotationResult.invalid();
        }

// Only ACTIVE tokens are allowed to continue.
        if (oldToken.getStatus() != RefreshTokenStatus.ACTIVE) {
            return RefreshRotationResult.invalid();
        }
// Continue with token status and expiration checks.
        Instant now = Instant.now();
        // 5. Validate token and session expiry.
        if (!oldToken.getExpiresAt().isAfter(now)
                || !session.getExpiresAt().isAfter(now)) {

            revokeSession(session);

            return RefreshRotationResult.invalid();
        }

        // 6. Verify the user still exists and is active.
        Users user = userRepository.findById(session.getUserId())
                .orElse(null);

        if (user == null
                || user.getAccountStatus() != AccountStatus.ACTIVE) {

            revokeSession(session);

            return RefreshRotationResult.invalid();
        }

        // 7. Generate the replacement token.
        String newRawToken = tokenGenerator.generate();

        UUID newTokenId = UUID.randomUUID();

        RefreshToken newToken = new RefreshToken();
        newToken.setId(newTokenId);
        newToken.setSessionId(session.getSessionId());
        newToken.setTokenHash(hashService.hash(newRawToken));
        newToken.setStatus(RefreshTokenStatus.ACTIVE);
        newToken.setIssuedAt(now);

        // Do not extend beyond the absolute session expiry.
        Instant refreshExpiry = now.plus(
                Duration.ofDays(refreshTokenTtlDays)
        );

        if (refreshExpiry.isAfter(session.getExpiresAt())) {
            refreshExpiry = session.getExpiresAt();
        }

        newToken.setExpiresAt(refreshExpiry);

        // 8. Consume the old token and link its replacement.
        oldToken.setStatus(RefreshTokenStatus.USED);
        oldToken.setUsedAt(now);
        oldToken.setReplacedById(newTokenId);

        // Save the replacement first because the old token
        // has a foreign key pointing to it.
        // Insert the replacement token first.
        tokenRepository.saveAndFlush(newToken);

// Mark the previous token as consumed.
        oldToken.setStatus(RefreshTokenStatus.USED);
        oldToken.setUsedAt(now);
        oldToken.setReplacedById(newTokenId);

        tokenRepository.save(oldToken);

        // 9. Update the session's activity.
        session.setLastSeenAt(now);
        sessionRepository.save(session);

        // 10. Generate a fresh access token.
        String newAccessToken = jwtService.generateToken(
                user.getPublicId().toString()
        );

        return new RefreshRotationResult(
                RefreshRotationResult.RotationStatus.SUCCESS,
                newAccessToken,
                newRawToken,
                jwtService.getExpirationSeconds()
        );
    }
    private void revokeSession(UserSession session) {

        session.setRevokedAt(Instant.now());
        sessionRepository.save(session);

        tokenRepository.revokeActiveTokens(
                session.getSessionId(),
                RefreshTokenStatus.ACTIVE,
                RefreshTokenStatus.REVOKED
        );
    }
    @Transactional
    public void revoke(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        byte[] tokenHash = hashService.hash(rawToken);

        // Find the session reference without a lock.
        RefreshToken reference = tokenRepository
                .findByTokenHash(tokenHash)
                .orElse(null);

        if (reference == null) {
            return;
        }

        // Always lock the session before locking its token.
        UserSession session = sessionRepository
                .findByIdForUpdate(reference.getSessionId())
                .orElse(null);

        if (session == null || session.getRevokedAt() != null) {
            return;
        }

        RefreshToken token = tokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        if (token == null
                || !token.getSessionId().equals(session.getSessionId())) {
            return;
        }

        // Logout revokes the entire device session.
        revokeSession(session);
    }
}
