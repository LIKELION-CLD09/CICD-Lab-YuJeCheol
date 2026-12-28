package com.yion.reservation.api.auth.logout;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.domain.refresh_token.RefreshToken;
import com.yion.reservation.domain.refresh_token.RefreshTokenRepo;

import lombok.RequiredArgsConstructor;

/**
 * 로그아웃 서비스
 */
@Service
@RequiredArgsConstructor
public class LogoutService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final RefreshTokenRepo refreshTokenRepo;

    @Transactional
    public void logout(Long userId) {
        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        List<RefreshToken> activeTokens = refreshTokenRepo.findAllByUser_IdAndRevokedAtIsNull(userId);
        activeTokens.forEach(token -> token.revoke(now));
    }
}