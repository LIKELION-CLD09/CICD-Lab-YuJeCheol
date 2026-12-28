package com.yion.reservation.api.auth.refresh_token.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * 리프레시 토큰 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "토큰 재발급 요청")
public class RefreshTokenInput {

    @Schema(description = "기존 Refresh Token", example = "eyJhbGciOiJIUzI1NiJ9...")
    @NotBlank(message = "리프레시 토큰은 필수입니다.")
    private String refreshToken;
}
