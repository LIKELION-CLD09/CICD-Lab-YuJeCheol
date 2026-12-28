package com.yion.reservation.api.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 로그인 및 토큰 재발급 공통 응답 DTO
 */
@Schema(description = "인증 토큰 응답")
public record AuthTokenDto (
        @Schema(description = "Access Token", example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,
        @Schema(description = "Refresh Token", example = "eyJhbGciOiJIUzI1NiJ9...")
        String refreshToken
) {
}
