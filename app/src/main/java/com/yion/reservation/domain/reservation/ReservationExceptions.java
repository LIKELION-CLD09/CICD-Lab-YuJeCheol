package com.yion.reservation.domain.reservation;

import org.springframework.http.HttpStatus;

import com.yion.reservation.global.exception.BaseException;

/**
 * 예약 관련 도메인 예외
 */
public class ReservationExceptions {

    /**
     * 예약을 찾을 수 없는 경우 (404)
     */
    public static class ReservationNotFoundException extends BaseException {
        public ReservationNotFoundException() {
            super("RESERVATION_NOT_FOUND", HttpStatus.NOT_FOUND, "예약을 찾을 수 없습니다.");
        }
    }

    /**
     * 타인의 예약에 조회·취소 등 접근을 시도한 경우 (403)
     */
    public static class ReservationOwnerMismatchException extends BaseException {
        public ReservationOwnerMismatchException() {
            super("RESERVATION_OWNER_MISMATCH", HttpStatus.FORBIDDEN, "본인의 예약만 접근할 수 있습니다.");
        }
    }

    /**
     * 동일 자원의 유효 예약과 시간이 겹치는 경우 (409)
     */
    public static class ReservationTimeConflictException extends BaseException {
        public ReservationTimeConflictException() {
            super("RESERVATION_TIME_CONFLICT", HttpStatus.CONFLICT, "해당 시간대에 이미 예약이 존재합니다.");
        }
    }

    /**
     * 허용되지 않은 예약 상태 전이 또는 시간 조건을 위반한 상태 변경인 경우 (409)
     */
    public static class InvalidReservationStatusException extends BaseException {
        public InvalidReservationStatusException(String message) {
            super("INVALID_RESERVATION_STATUS", HttpStatus.CONFLICT, message);
        }
    }

    /**
     * 과거·역전·최소/최대 예약 시간·14일 초과 등 시간 범위 규칙을 위반한 경우 (400)
     */
    public static class InvalidReservationTimeException extends BaseException {
        public InvalidReservationTimeException(String message) {
            super("VALIDATION_ERROR", HttpStatus.BAD_REQUEST, message);
        }
    }
}