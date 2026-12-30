package com.kavin.chatApplication.repository;

import com.kavin.chatApplication.entity.RefreshToken;
import com.kavin.chatApplication.enums.RefreshTokenStatus;
import jakarta.persistence.LockModeType;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT token FROM RereshToken token 
        WHERE token.tokenHash= :hash
""")
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("hash") byte[] hashnext

    );
    Optional<RefreshToken> findByTokenHash(byte[] tokenHash);
    List<RefreshToken> findBySessionIdAndStatus(
            UUID sessionId,
            RefreshTokenStatus status
    );
    @Modifying
    @Query("""
        UPDATE RefreshToken token SET token.status= :rewokedStatus
        WHERE token.sessionId= :sessionId AND token.status= :activeStatus
""")
    int revokeActiveTokens(
            @Param("sessionId") UUID sessionId,
            @Param("activeStatus") RefreshTokenStatus activeStatus,
            @Param("revokedStatus") RefreshTokenStatus revokedStatus
    );
}