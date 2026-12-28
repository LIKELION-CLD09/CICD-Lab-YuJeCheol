package com.yion.reservation.api.auth.refresh_token;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.auth.dto.AuthTokenDto;
import com.yion.reservation.api.auth.refresh_token.dto.RefreshTokenInput;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 리프레시 토큰 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "인증", description = "회원가입, 로그인 및 토큰 API")
public class RefreshTokenController {

    private final RefreshTokenService refreshTokenService;

    @Operation(summary = "Access Token 재발급")
    @PostMapping("/api/v1/auth/refresh-token")
    public ApiResponse<AuthTokenDto> refresh(@Valid @RequestBody RefreshTokenInput request) {
        return ApiResponse.ok(refreshTokenService.refresh(request));
    }
}
