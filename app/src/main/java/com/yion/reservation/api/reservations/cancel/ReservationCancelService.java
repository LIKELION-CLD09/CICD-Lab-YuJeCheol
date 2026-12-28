package com.yion.reservation.api.reservations.cancel;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.global.security.SecurityExceptions;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 본인 예약 취소 서비스
 */
@Service
@RequiredArgsConstructor
public class ReservationCancelService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final ReservationRepo reservationRepo;
    private final ResourceRepo resourceRepo;

    /**
     * 본인 소유·상태({@code PENDING}/{@code APPROVED})·시작 전({@code now < startAt}) 조건 검증 후 예약 취소
     */
    @Transactional
    public ReservationDto cancel(AuthUserPrincipal authUser, Long reservationId) {
        if (authUser.isAdmin()) {
            throw new SecurityExceptions.AccessDeniedException();
        }

        // 모든 예약 변경 경로와 동일한 락 순서 유지를 위해 자원 락 선획득 후 예약 조회
        Long resourceId = reservationRepo.findResourceIdById(reservationId)
                .orElseThrow(ReservationExceptions.ReservationNotFoundException::new);

        resourceRepo.findByIdForUpdate(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        Reservation reservation = reservationRepo.findByIdWithUserAndResource(reservationId)
                .orElseThrow(ReservationExceptions.ReservationNotFoundException::new);

        if (!reservation.isOwnedBy(authUser.userId())) {
            throw new ReservationExceptions.ReservationOwnerMismatchException();
        }

        if (!reservation.getStatus().isActiveConflictTarget()) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "취소할 수 없는 예약 상태입니다: " + reservation.getStatus()
            );
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        if (!now.isBefore(reservation.getStartAt())) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "시작 시각 이후의 예약은 취소할 수 없습니다."
            );
        }

        reservation.cancel();
        return ReservationDto.from(reservation);
    }
}