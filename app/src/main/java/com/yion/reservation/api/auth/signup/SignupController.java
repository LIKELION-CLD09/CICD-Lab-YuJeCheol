package com.yion.reservation.api.auth.signup;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.auth.signup.dto.SignupInput;
import com.yion.reservation.api.auth.signup.dto.SignupDto;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 회원가입 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "인증", description = "회원가입, 로그인 및 토큰 API")
public class SignupController {

    private final SignupService signupService;

    @Operation(summary = "회원가입", description = "일반 사용자 계정을 생성합니다. 가입 역할은 USER로 고정됩니다.")
    @PostMapping("/api/v1/auth/signup")
    public ResponseEntity<ApiResponse<SignupDto>> signup(@Valid @RequestBody SignupInput request) {
        return ApiResponse.created(signupService.signup(request));
    }
}
