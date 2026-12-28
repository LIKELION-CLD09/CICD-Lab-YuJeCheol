package com.yion.reservation.api.admin.reservations.mark_returned;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.reservations.dto.AdminReservationDto;
import com.yion.reservation.api.admin.reservations.support.AdminReservationLockHelper;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationStatus;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 반납 완료 서비스
 */
@Service
@RequiredArgsConstructor
public class AdminReservationReturnService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final AdminReservationLockHelper lockHelper;

    /**
     * {@code APPROVED} 상태이면서 예약 종료 시각 이후({@code now >= endAt})인 예약을 {@code RETURNED} 처리
     */
    @Transactional
    public AdminReservationDto markReturned(Long reservationId) {
        Reservation reservation = lockHelper.loadWithResourceLock(reservationId);

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "예약 확정(APPROVED) 상태의 예약만 반납 완료 처리할 수 있습니다."
            );
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        if (now.isBefore(reservation.getEndAt())) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "예약 종료 시각 이후에만 반납 완료 처리할 수 있습니다."
            );
        }

        reservation.markReturned();
        return AdminReservationDto.from(reservation);
    }
}