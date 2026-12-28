package com.yion.reservation.api.auth.signup.dto;

import com.yion.reservation.domain.user.User;
import com.yion.reservation.domain.user.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 회원가입 응답
 * @param id
 * @param email
 * @param name
 * @param role
 */
@Schema(description = "회원가입 응답")
public record SignupDto(
        @Schema(description = "사용자 ID", example = "1")
        Long id,
        @Schema(description = "이메일", example = "newuser@yion.com")
        String email,
        @Schema(description = "이름", example = "홍길동")
        String name,
        @Schema(description = "역할", example = "USER")
        UserRole role
) {
    public static SignupDto from(User user) {
        return new SignupDto(user.getId(), user.getEmail(), user.getName(), user.getRole());
    }
}
