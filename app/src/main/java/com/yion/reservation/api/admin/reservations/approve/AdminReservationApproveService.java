package com.yion.reservation.api.admin.reservations.approve;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.reservations.dto.AdminReservationDto;
import com.yion.reservation.api.admin.reservations.support.AdminReservationLockHelper;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.domain.reservation.ReservationStatus;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceType;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 예약 승인 서비스
 */
@Service
@RequiredArgsConstructor
public class AdminReservationApproveService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");
    private static final List<ReservationStatus> CONFLICT_TARGET_STATUSES =
            List.of(ReservationStatus.PENDING, ReservationStatus.APPROVED);

    private final AdminReservationLockHelper lockHelper;
    private final ReservationRepo reservationRepo;

    /**
     * 승인 대기({@code PENDING}) 상태의 장비 예약 승인 (자원 상태·시작 전·시간 중복 재검증 포함)
     */
    @Transactional
    public AdminReservationDto approve(Long reservationId) {
        Reservation reservation = lockHelper.loadWithResourceLock(reservationId);
        Resource resource = reservation.getResource();

        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "승인 대기(PENDING) 상태의 예약만 승인할 수 있습니다."
            );
        }

        if (resource.getType() != ResourceType.EQUIPMENT) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "공용 장비 예약만 관리자 승인이 가능합니다."
            );
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        if (!now.isBefore(reservation.getStartAt())) {
            throw new ReservationExceptions.InvalidReservationStatusException(
                    "시작 시각이 지난 예약은 승인할 수 없습니다."
            );
        }

        if (!resource.isActive()) {
            throw new ResourceExceptions.ResourceUnavailableException("비활성화된 자원의 예약은 승인할 수 없습니다.");
        }
        if (!resource.getStatus().isAvailable()) {
            throw new ResourceExceptions.ResourceUnavailableException("현재 예약 가능한 상태의 자원이 아닙니다.");
        }

        boolean hasConflict = reservationRepo
                .existsByResource_IdAndIdNotAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
                        resource.getId(),
                        reservation.getId(),
                        CONFLICT_TARGET_STATUSES,
                        reservation.getEndAt(),
                        reservation.getStartAt()
                );
        if (hasConflict) {
            throw new ReservationExceptions.ReservationTimeConflictException();
        }

        reservation.approve();
        return AdminReservationDto.from(reservation);
    }
}