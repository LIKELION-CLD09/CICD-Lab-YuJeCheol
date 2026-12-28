package com.yion.reservation.api.admin.reservations.support;

import org.springframework.stereotype.Component;

import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 예약 처리 시 일관된 락 순서({@code Resource} 락 선획득 후 {@code Reservation} 조회)를 보장하는 헬퍼
 */
@Component
@RequiredArgsConstructor
public class AdminReservationLockHelper {

    private final ReservationRepo reservationRepo;
    private final ResourceRepo resourceRepo;

    /**
     * 대상 자원에 비관적 쓰기 락({@code PESSIMISTIC_WRITE})을 먼저 획득한 뒤 예약 엔티티 조회
     */
    public Reservation loadWithResourceLock(Long reservationId) {
        Long resourceId = reservationRepo.findResourceIdById(reservationId)
                .orElseThrow(ReservationExceptions.ReservationNotFoundException::new);

        resourceRepo.findByIdForUpdate(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        return reservationRepo.findByIdWithUserAndResource(reservationId)
                .orElseThrow(ReservationExceptions.ReservationNotFoundException::new);
    }
}