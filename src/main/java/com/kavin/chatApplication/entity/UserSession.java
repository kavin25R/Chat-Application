package com.kavin.chatApplication.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_session")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSession {
    @Id
    @JdbcTypeCode(SqlTypes.BIGINT)
    @Column(name="session_id", columnDefinition = "BINARY(16")
    private UUID sessionId;
    @Column(name = "user_id",nullable = false)
    private Long userId;
    @Column(name = "device_name", length = 100)
    private String deviceName;
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "last_seen_at")
    private Instant lastSeenAt;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;
    @Column(name = "ip_address")
    private String ipAddress;

    @PrePersist
    public void onCreate() {
        if (sessionId == null) {
            sessionId = UUID.randomUUID();
        }

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
