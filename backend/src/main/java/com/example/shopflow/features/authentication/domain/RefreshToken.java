package com.example.shopflow.features.authentication.domain;


import com.example.shopflow.features.user.domain.AppUser;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private AppUser user;

    @Column(name = "token_hash",nullable = false,length = 64)
    private String tokenHash;

    @Column(name = "expires_at",nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "created_at",nullable = false,updatable = false)
    private  Instant createdAt;

    public RefreshToken(
            AppUser user,
            String tokenHash,
            Instant expiresAt
    ){
        this.user= user;
        this.tokenHash= tokenHash;
        this.expiresAt = expiresAt;
    }

    @PrePersist
    protected void onCreated(){
        if (createdAt == null) {
            createdAt= Instant.now();
        }
    }

    public void revoke(){
        if (revokedAt == null) {
            revokedAt= Instant.now();
        }
    }

    public boolean isRevoked(){
        return revokedAt !=null;
    }

    public boolean isExpired(){
        return !expiresAt.isAfter(Instant.now());
    }

}
