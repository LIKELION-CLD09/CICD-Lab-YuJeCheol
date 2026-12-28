package com.yion.reservation.global.security;

import org.springframework.http.HttpStatus;

import com.yion.reservation.global.exception.BaseException;

/**
 * Security 관련 예외
 */
public class SecurityExceptions {

    public static class AuthenticationRequiredException extends BaseException {
        public AuthenticationRequiredException() {
            super("AUTHENTICATION_REQUIRED", HttpStatus.UNAUTHORIZED, "인증이 필요합니다.");
        }
    }

    public static class InvalidTokenException extends BaseException {
        public InvalidTokenException() {
            super("INVALID_TOKEN", HttpStatus.UNAUTHORIZED, "유효하지 않거나 만료된 토큰입니다.");
        }
    }

    public static class RefreshTokenRevokedException extends BaseException {
        public RefreshTokenRevokedException() {
            super("REFRESH_TOKEN_REVOKED", HttpStatus.UNAUTHORIZED, "폐기된 리프레시 토큰입니다.");
        }
    }

    public static class AccessDeniedException extends BaseException {
        public AccessDeniedException() {
            super("ACCESS_DENIED", HttpStatus.FORBIDDEN, "접근 권한이 없습니다.");
        }
    }
}