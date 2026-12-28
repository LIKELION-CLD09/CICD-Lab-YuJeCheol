package com.yion.reservation.api.admin.reservations.reject;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.reservations.dto.AdminReservationDto;
import com.yion.reservation.api.admin.reservations.reject.dto.ReservationRejectInput;
import com.yion.reservation.api.admin.reservations.support.AdminReservationLockHelper;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationStatus;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 예약 반려 서비스
 */
@Service
@RequiredArgsConstructor
public class AdminReservationRejectService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final AdminReservationLockHelper lockHelper;

    /**
     * 예약 반려 처리 ({@code PENDING}은 시간 무관 가능, {@code APPROVED}는 시작 전 미래 예약만 가능)
     */
    @Transactional
    public AdminReservationDto reject(Long reservationId, ReservationRejectInput input) {
        Reservation reservation = lockHelper.loadWithResourceLock(reservationId);
        ReservationStatus status = reservation.getStatus();

        if (status == ReservationStatus.APPROVED) {
            LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
            if (!now.isBefore(reservation.getStartAt())) {
                throw new ReservationExceptions.InvalidReservationStatusException(
                        "이미 시작되었거나 종료된 확정 예약은 반려할 수 없습니다."
                );
            }
        } else if (status != ReservationStatus.PENDING) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "반려할 수 없는 예약 상태입니다: " + status
            );
        }

        reservation.reject(input.getReason().trim());
        return AdminReservationDto.from(reservation);
    }
}