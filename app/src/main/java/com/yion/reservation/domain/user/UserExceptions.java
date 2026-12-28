package com.yion.reservation.domain.user;

import org.springframework.http.HttpStatus;

import com.yion.reservation.global.exception.BaseException;

/**
 * 회원/인증 관련 도메인 예외
 */
public class UserExceptions {

    public static class EmailAlreadyExistsException extends BaseException {
        public EmailAlreadyExistsException() {
            super("USER_EMAIL_ALREADY_EXISTS", HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다.");
        }
    }

    public static class UserNotFoundException extends BaseException {
        public UserNotFoundException() {
            super("USER_NOT_FOUND", HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.");
        }
    }

    public static class InvalidCredentialsException extends BaseException {
        public InvalidCredentialsException() {
            super("INVALID_CREDENTIALS", HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다.");
        }
    }
}