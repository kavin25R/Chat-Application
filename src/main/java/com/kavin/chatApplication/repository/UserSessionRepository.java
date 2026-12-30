package com.kavin.chatApplication.repository;

import com.kavin.chatApplication.entity.UserSession;
import jakarta.persistence.LockModeType;
import org.hibernate.annotations.Parameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, UUID> {
    List<UserSession> findByUserId(Long userId);
    Optional<UserSession> findBySessionAndUserId(
            UUID sessionId,
            Long userId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT session FROM UesrSession session
        WHERE session.sessionId= :sessionId
""")
    Optional<UserSession> findByIdForUpdate(@Param("session") UUID sessionId);
}
