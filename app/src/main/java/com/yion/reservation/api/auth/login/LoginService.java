package com.yion.reservation.api.auth.login;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.auth.dto.AuthTokenDto;
import com.yion.reservation.api.auth.login.dto.LoginInput;
import com.yion.reservation.domain.refresh_token.RefreshToken;
import com.yion.reservation.domain.refresh_token.RefreshTokenRepo;
import com.yion.reservation.domain.user.User;
import com.yion.reservation.domain.user.UserExceptions;
import com.yion.reservation.domain.user.UserRepo;
import com.yion.reservation.global.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;


/**
 * 로그인 서비스
 */
@Service
@RequiredArgsConstructor
public class LoginService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final UserRepo userRepo;
    private final RefreshTokenRepo refreshTokenRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthTokenDto login(LoginInput request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepo.findByEmail(normalizedEmail)
                .orElseThrow(UserExceptions.InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UserExceptions.InvalidCredentialsException();
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);

        // 사용자당 활성 Refresh Token 1개 유지 정책: 기존 활성 토큰 모두 폐기
        List<RefreshToken> activeTokens = refreshTokenRepo.findAllByUser_IdAndRevokedAtIsNull(user.getId());
        activeTokens.forEach(token -> token.revoke(now));

        JwtTokenProvider.TokenResult accessToken =
                jwtTokenProvider.createAccessToken(user.getId(), user.getEmail(), user.getRole());
        JwtTokenProvider.TokenResult refreshToken =
                jwtTokenProvider.createRefreshToken(user.getId(), user.getEmail(), user.getRole());

        String refreshTokenHash = jwtTokenProvider.hashToken(refreshToken.token());
        refreshTokenRepo.save(RefreshToken.create(user, refreshTokenHash, refreshToken.expiresAt()));

        return new AuthTokenDto(accessToken.token(), refreshToken.token());
    }
}