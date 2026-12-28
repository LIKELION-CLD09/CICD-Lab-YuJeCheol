package com.yion.reservation.api.auth.logout;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;


/**
 * 로그아웃 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "인증", description = "회원가입, 로그인 및 토큰 API")
@SecurityRequirement(name = "bearerAuth")
public class LogoutController {

    private final LogoutService logoutService;

    @Operation(summary = "로그아웃", description = "현재 사용자의 Refresh Token을 폐기합니다.")
    @PostMapping("/api/v1/auth/logout")
    public ApiResponse<Boolean> logout(@AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser) {
        logoutService.logout(authUser.userId());
        return ApiResponse.ok("로그아웃되었습니다.", true);
    }
}
