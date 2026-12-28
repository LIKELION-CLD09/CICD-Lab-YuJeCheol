package com.yion.reservation.global.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * 예외 공통 부모 클래스
 */
@Getter
public class BaseException extends RuntimeException {

    private final String code;
    private final HttpStatus httpStatus;

    public BaseException(String code, HttpStatus httpStatus, String message) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }
}