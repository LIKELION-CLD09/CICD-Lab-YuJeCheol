package com.yion.reservation.api.admin.resources.support;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.domain.reservation.ReservationStatus;
import com.yion.reservation.domain.resource.ResourceExceptions;

import lombok.RequiredArgsConstructor;

/**
 * 자원 상태 변경 및 비활성화 시 기존 예약 충돌 검증·강제 일괄 반려 처리기
 */
@Component
@RequiredArgsConstructor
public class ResourceReservationConflictGuard {

    private static final List<ReservationStatus> FUTURE_BLOCKING_STATUSES =
            List.of(ReservationStatus.PENDING, ReservationStatus.APPROVED);

    private final ReservationRepo reservationRepo;

    /**
     * 현재 이용 중 예약 차단, 시작 전 미래 예약 확인 및 {@code force=true} 시 일괄 {@code REJECTED} 처리
     */
    public void handleExistingReservations(Long resourceId, LocalDateTime now, boolean force, String reason) {
        if (force && (reason == null || reason.isBlank())) {
            throw new ResourceExceptions.InvalidResourceRequestException("강제 처리(force=true) 시 반려 사유는 필수입니다.");
        }

        // 현재 이용 중(APPROVED, startAt <= now < endAt)인 예약이 있으면 force 여부와 무관하게 차단
        boolean inUseExists = reservationRepo
                .existsByResource_IdAndStatusAndStartAtLessThanEqualAndEndAtGreaterThan(
                        resourceId,
                        ReservationStatus.APPROVED,
                        now,
                        now
                );
        if (inUseExists) {
            throw new ResourceExceptions.ResourceUnavailableException("현재 이용 중인 예약이 있어 처리할 수 없습니다.");
        }

        // 시작 전 미래 유효 예약(PENDING, APPROVED) 확인
        List<Reservation> futureReservations = reservationRepo
                .findAllByResource_IdAndStatusInAndStartAtAfter(
                        resourceId,
                        FUTURE_BLOCKING_STATUSES,
                        now
                );

        if (futureReservations.isEmpty()) {
            return;
        }

        if (!force) {
            throw new ResourceExceptions.ResourceUnavailableException(
                    "시작 전 예약이 존재합니다. 강제 처리하려면 force=true와 사유를 입력하세요."
            );
        }

        String trimmedReason = reason.trim();
        futureReservations.forEach(reservation -> reservation.reject(trimmedReason));
    }
}