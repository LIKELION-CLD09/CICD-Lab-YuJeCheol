package com.yion.reservation.domain.refresh_token;

import java.time.LocalDateTime;

import com.yion.reservation.domain.base.BaseEntity;
import com.yion.reservation.domain.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * Refresh Token 엔티티
 */
@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(
                        name = "idx_refresh_tokens_user_state",
                        columnList = "user_id, revoked_at, expires_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token_hash", nullable = false, unique = true)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    private RefreshToken(User user, String tokenHash, LocalDateTime expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    /**
     * Refresh Token 엔티티 생성
     * @param user      토큰 소유 사용자
     * @param tokenHash SHA-256 hex로 해시된 Refresh Token 값 (원문 및 BCrypt 불가)
     * @param expiresAt 토큰 만료 시각
     * @return 생성된 Refresh Token 엔티티
     */
    public static RefreshToken create(User user, String tokenHash, LocalDateTime expiresAt) {
        return new RefreshToken(user, tokenHash, expiresAt);
    }

    /**
     * 토큰 폐기 처리 (로그아웃, 재로그인, 토큰 재발급 시 사용)
     * @param now 폐기 처리 기준 시각
     */
    public void revoke(LocalDateTime now) {
        if (this.revokedAt == null) {
            this.revokedAt = now;
        }
    }

    /**
     * 토큰 폐기 여부 확인
     * @return revokedAt이 있으면 true 반환
     */
    public boolean isRevoked() {
        return this.revokedAt != null;
    }

    /**
     * 토큰 만료 여부 확인
     * @param now 비교 기준 현재 시각
     * @return 만료되었으면 (expiresAt <= now)  true 반환
     */
    public boolean isExpired(LocalDateTime now) {
        return !this.expiresAt.isAfter(now);
    }
}