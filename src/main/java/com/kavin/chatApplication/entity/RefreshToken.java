package com.kavin.chatApplication.entity;

import com.kavin.chatApplication.enums.RefreshTokenStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "refresh_tokens",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_refresh_token_hash",
                        columnNames = "token_hash"
                )
        },
        indexes = {
                @Index(
                        name = "idx_refresh_session",
                        columnList = "session_id"
                )
        }
)
@AllArgsConstructor
@NoArgsConstructor
public class RefreshToken {
    @Id
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private UUID id;
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(
            name = "session_id",
            nullable = false,
            columnDefinition = "BINARY(16)"
    )
    private UUID sessionId;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(
            name = "token_hash",
            nullable = false,
            unique = true,
            columnDefinition = "BINARY(32)"
    )
    private byte[] tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RefreshTokenStatus status;

    @Column(name = "issued_at", nullable = false)
    private Instant issuedAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(
            name = "replaced_by_id",
            columnDefinition = "BINARY(16)"
    )
    private UUID replacedById;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }

        if (issuedAt == null) {
            issuedAt = Instant.now();
        }

        if (status == null) {
            status = RefreshTokenStatus.ACTIVE;
        }
    }

    public void setSessionId(UUID sessionId){
        this.sessionId=sessionId;
    }
    public UUID getSessionId() {
        return sessionId;
    }
}
