package com.kavin.chatApplication.entity;

import com.kavin.chatApplication.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="public_id", nullable = false, unique = true, updatable = false)
    private UUID publicId;
    @Column(nullable = false, unique = true, length =50)
    private String username;
    @Column(nullable = false,unique = true,length = 254)
    private String email;
    @Column(unique = true,length = 20)
    private String phone;
    @Column(name="password_hash", nullable = false)
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @Column(name ="account_status", nullable = false)
    private AccountStatus accountStatus=AccountStatus.ACTIVE;
    @Column(name="created_at", nullable = false)
    private Instant createdAt;
    @Column(name="updated_at",nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate(){
        if(publicId==null){
            publicId=UUID.randomUUID();
        }
        createdAt=Instant.now();
        updatedAt=createdAt;
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt=Instant.now();
    }

}
