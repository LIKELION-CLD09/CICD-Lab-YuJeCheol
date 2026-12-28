package com.yion.reservation.global.security.auth_user;

import com.yion.reservation.domain.user.UserRole;

/**
 * SecurityContext에 저장되는 사용자 정보
 */
public record AuthUserPrincipal(
        Long userId,
        UserRole role
) {
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }
}