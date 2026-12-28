package com.yion.reservation.api.reservations.detail;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 예약 상세 조회 서비스
 */
@Service
@RequiredArgsConstructor
public class ReservationDetailService {

    private final ReservationRepo reservationRepo;

    /**
     * 예약 단건 상세 조회 (관리자가 아닌 경우 본인 소유 여부 검증)
     */
    @Transactional(readOnly = true)
    public ReservationDto getDetail(AuthUserPrincipal authUser, Long reservationId) {
        Reservation reservation = reservationRepo.findByIdWithUserAndResource(reservationId)
                .orElseThrow(ReservationExceptions.ReservationNotFoundException::new);

        if (!authUser.isAdmin() && !reservation.isOwnedBy(authUser.userId())) {
            throw new ReservationExceptions.ReservationOwnerMismatchException();
        }

        return ReservationDto.from(reservation);
    }
}