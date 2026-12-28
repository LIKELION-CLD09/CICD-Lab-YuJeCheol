package com.yion.reservation.api.auth.refresh_token;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.auth.dto.AuthTokenDto;
import com.yion.reservation.api.auth.refresh_token.dto.RefreshTokenInput;
import com.yion.reservation.domain.refresh_token.RefreshToken;
import com.yion.reservation.domain.refresh_token.RefreshTokenRepo;
import com.yion.reservation.domain.user.User;
import com.yion.reservation.global.security.SecurityExceptions;
import com.yion.reservation.global.security.jwt.JwtTokenProvider;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;

/**
 * 리프레시 토큰 서비스
 */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final RefreshTokenRepo refreshTokenRepo;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthTokenDto refresh(RefreshTokenInput request) {
        String rawRefreshToken = request.getRefreshToken().trim();

        Claims claims;
        try {
            claims = jwtTokenProvider.parseClaims(rawRefreshToken);
            if (!jwtTokenProvider.isRefreshToken(claims)) {
                throw new SecurityExceptions.InvalidTokenException();
            }
        } catch (JwtException | IllegalArgumentException e) {
            throw new SecurityExceptions.InvalidTokenException();
        }

        String tokenHash = jwtTokenProvider.hashToken(rawRefreshToken);
        RefreshToken storedToken = refreshTokenRepo.findByTokenHashForUpdate(tokenHash)
                .orElseThrow(SecurityExceptions.InvalidTokenException::new);

        if (storedToken.isRevoked()) {
            throw new SecurityExceptions.RefreshTokenRevokedException();
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        if (storedToken.isExpired(now)) {
            throw new SecurityExceptions.InvalidTokenException();
        }

        // 기존 Refresh Token 폐기 후 새 토큰 쌍 발급
        storedToken.revoke(now);

        User user = storedToken.getUser();
        JwtTokenProvider.TokenResult newAccessToken =
                jwtTokenProvider.createAccessToken(user.getId(), user.getEmail(), user.getRole());
        JwtTokenProvider.TokenResult newRefreshToken =
                jwtTokenProvider.createRefreshToken(user.getId(), user.getEmail(), user.getRole());

        String newTokenHash = jwtTokenProvider.hashToken(newRefreshToken.token());
        refreshTokenRepo.save(RefreshToken.create(user, newTokenHash, newRefreshToken.expiresAt()));

        return new AuthTokenDto(newAccessToken.token(), newRefreshToken.token());
    }
}