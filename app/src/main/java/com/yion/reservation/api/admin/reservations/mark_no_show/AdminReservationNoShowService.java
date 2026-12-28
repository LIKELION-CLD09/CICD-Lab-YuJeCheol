package com.yion.reservation.api.admin.reservations.mark_no_show;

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
 * 관리자 노쇼 처리 서비스
 */
@Service
@RequiredArgsConstructor
public class AdminReservationNoShowService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");
    private static final long NO_SHOW_GRACE_MINUTES = 15L;

    private final AdminReservationLockHelper lockHelper;

    /**
     * {@code APPROVED} 상태이면서 시작 시각 15분 이후({@code now >= startAt + 15분})인 예약을 {@code NO_SHOW} 처리
     */
    @Transactional
    public AdminReservationDto markNoShow(Long reservationId) {
        Reservation reservation = lockHelper.loadWithResourceLock(reservationId);

        if (reservation.getStatus() != ReservationStatus.APPROVED) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "예약 확정(APPROVED) 상태의 예약만 노쇼 처리할 수 있습니다."
            );
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime availableAt = reservation.getStartAt().plusMinutes(NO_SHOW_GRACE_MINUTES);
        if (now.isBefore(availableAt)) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "예약 시작 시각 15분 이후부터 노쇼 처리할 수 있습니다."
            );
        }

        reservation.markNoShow();
        return AdminReservationDto.from(reservation);
    }
}