package com.yion.reservation.api.auth.login;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.auth.dto.AuthTokenDto;
import com.yion.reservation.api.auth.login.dto.LoginInput;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 로그인 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "인증", description = "회원가입, 로그인 및 토큰 API")
public class LoginController {

    private final LoginService loginService;

    @Operation(summary = "로그인", description = "이메일과 비밀번호로 Access Token과 Refresh Token을 발급합니다.")
    @PostMapping("/api/v1/auth/login")
    public ApiResponse<AuthTokenDto> login(@Valid @RequestBody LoginInput request) {
        return ApiResponse.ok(loginService.login(request));
    }
}
