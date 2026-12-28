package com.yion.reservation.global.security.jwt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.yion.reservation.domain.user.UserRole;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * JWT 액세스/리프레시 토큰 생성·검증 및 SHA-256 해시 유틸
 */
@Component
public class JwtTokenProvider {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String TOKEN_TYPE_ACCESS = "ACCESS";
    private static final String TOKEN_TYPE_REFRESH = "REFRESH";
    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final SecretKey secretKey;
    private final Duration accessTokenExpiration;
    private final Duration refreshTokenExpiration;

    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-expiration}") Duration accessTokenExpiration,
            @Value("${app.jwt.refresh-token-expiration}") Duration refreshTokenExpiration
    ) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalArgumentException("JWT secret은 최소 32바이트 이상이어야 합니다.");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    public TokenResult createAccessToken(Long userId, String email, UserRole role) {
        return createToken(userId, email, role, TOKEN_TYPE_ACCESS, accessTokenExpiration);
    }

    public TokenResult createRefreshToken(Long userId, String email, UserRole role) {
        return createToken(userId, email, role, TOKEN_TYPE_REFRESH, refreshTokenExpiration);
    }

    private TokenResult createToken(
            Long userId,
            String email,
            UserRole role,
            String tokenType,
            Duration expiration
    ) {
        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime expiresAt = now.plus(expiration);

        Date issuedAtDate = Date.from(now.atZone(SEOUL_ZONE).toInstant());
        Date expiresAtDate = Date.from(expiresAt.atZone(SEOUL_ZONE).toInstant());

        String token = Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(email)
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ROLE, role.name())
                .claim(CLAIM_TOKEN_TYPE, tokenType)
                .issuedAt(issuedAtDate)
                .expiration(expiresAtDate)
                .signWith(secretKey)
                .compact();

        return new TokenResult(token, expiresAt);
    }

    /**
     * 토큰 서명·만료 검증 후 Claims 반환
     */
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isAccessToken(Claims claims) {
        return TOKEN_TYPE_ACCESS.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public boolean isRefreshToken(Claims claims) {
        return TOKEN_TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class));
    }

    public Long extractUserId(Claims claims) {
        Object rawUserId = claims.get(CLAIM_USER_ID);
        if (rawUserId instanceof Number number) {
            return number.longValue();
        }
        throw new IllegalArgumentException("토큰에 유효한 userId가 없습니다.");
    }

    public UserRole extractRole(Claims claims) {
        String rawRole = claims.get(CLAIM_ROLE, String.class);
        if (rawRole == null || rawRole.isBlank()) {
            throw new IllegalArgumentException("토큰에 유효한 role이 없습니다.");
        }
        return UserRole.valueOf(rawRole);
    }

    public Authentication getAuthentication(Claims claims) {
        Long userId = extractUserId(claims);
        UserRole role = extractRole(claims);

        AuthUserPrincipal principal = new AuthUserPrincipal(userId, role);
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role.name()));

        return new UsernamePasswordAuthenticationToken(principal, null, authorities);
    }

    /**
     * Refresh Token 원문을 DB 저장용 SHA-256 hex 문자열로 해시
     */
    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 알고리즘을 사용할 수 없습니다.", e);
        }
    }

    public record TokenResult(String token, LocalDateTime expiresAt) {
    }
}