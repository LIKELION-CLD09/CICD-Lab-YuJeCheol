package com.yion.reservation.api.reservations.support;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.yion.reservation.domain.reservation.ReservationExceptions;

/**
 * 예약 신청 시간 범위 규칙 검증기
 */
@Component
public class ReservationTimeValidator {

    private static final Duration MIN_DURATION = Duration.ofMinutes(30);
    private static final Duration MAX_DURATION = Duration.ofHours(4);
    private static final long MAX_ADVANCE_DAYS = 14L;

    /**
     * 예약 시작/종료 시각의 유효성(미래 시각, 14일 이내, 역전 방지, 30분~4시간 범위) 검증
     */
    public void validateForCreate(LocalDateTime startAt, LocalDateTime endAt, LocalDateTime now) {
        if (!startAt.isAfter(now)) {
            throw new ReservationExceptions.InvalidReservationTimeException(
                    "예약 시작 시각은 현재 시각 이후여야 합니다."
            );
        }

        if (startAt.isAfter(now.plusDays(MAX_ADVANCE_DAYS))) {
            throw new ReservationExceptions.InvalidReservationTimeException(
                    "예약은 현재 시각 기준 14일 이내의 시작 시각만 신청할 수 있습니다."
            );
        }

        if (!endAt.isAfter(startAt)) {
            throw new ReservationExceptions.InvalidReservationTimeException(
                    "종료 시각은 시작 시각보다 늦어야 합니다."
            );
        }

        Duration duration = Duration.between(startAt, endAt);
        if (duration.compareTo(MIN_DURATION) < 0 || duration.compareTo(MAX_DURATION) > 0) {
            throw new ReservationExceptions.InvalidReservationTimeException(
                    "1회 예약 시간은 최소 30분 이상, 최대 4시간 이하만 가능합니다."
            );
        }
    }
}