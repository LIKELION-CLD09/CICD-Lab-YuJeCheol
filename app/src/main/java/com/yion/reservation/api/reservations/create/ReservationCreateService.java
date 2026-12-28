package com.yion.reservation.api.reservations.create;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.reservations.create.dto.ReservationCreateInput;
import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.api.reservations.support.ReservationTimeValidator;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.domain.reservation.ReservationStatus;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.domain.user.User;
import com.yion.reservation.domain.user.UserExceptions;
import com.yion.reservation.domain.user.UserRepo;
import com.yion.reservation.global.security.SecurityExceptions;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 예약 신청 서비스
 */
@Service
@RequiredArgsConstructor
public class ReservationCreateService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");
    private static final List<ReservationStatus> CONFLICT_TARGET_STATUSES =
            List.of(ReservationStatus.PENDING, ReservationStatus.APPROVED);

    private final ResourceRepo resourceRepo;
    private final UserRepo userRepo;
    private final ReservationRepo reservationRepo;
    private final ReservationTimeValidator timeValidator;

    /**
     * 예약 시간·자원 상태·시간 중복을 검증하고 자원 유형에 따라 확정/대기 예약 생성 (비관적 락 적용)
     */
    @Transactional
    public ReservationDto create(AuthUserPrincipal authUser, ReservationCreateInput input) {
        if (authUser.isAdmin()) {
            throw new SecurityExceptions.AccessDeniedException();
        }

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime startAt = input.getStartAt().truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime endAt = input.getEndAt().truncatedTo(ChronoUnit.SECONDS);

        // 1. DB 락 획득 전 시간 규칙 먼저 검증 (잘못된 요청은 즉시 400 반환)
        timeValidator.validateForCreate(startAt, endAt, now);

        // 2. 대상 자원에 PESSIMISTIC_WRITE 락 획득
        Resource resource = resourceRepo.findByIdForUpdate(input.getResourceId())
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        // 3. 자원 활성·상태 검증 (비활성, 점검중, 사용불가 차단)
        if (!resource.isActive()) {
            throw new ResourceExceptions.ResourceUnavailableException("비활성화된 자원은 예약할 수 없습니다.");
        }
        if (!resource.getStatus().isAvailable()) {
            throw new ResourceExceptions.ResourceUnavailableException("현재 예약 가능한 상태의 자원이 아닙니다.");
        }

        // 4. 동일 자원 유효 예약(PENDING, APPROVED)과 반개구간 [startAt, endAt) 겹침 검증
        boolean hasConflict = reservationRepo
                .existsByResource_IdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
                        resource.getId(),
                        CONFLICT_TARGET_STATUSES,
                        endAt,
                        startAt
                );
        if (hasConflict) {
            throw new ReservationExceptions.ReservationTimeConflictException();
        }

        User user = userRepo.findById(authUser.userId())
                .orElseThrow(UserExceptions.UserNotFoundException::new);

        String trimmedPurpose = input.getPurpose().trim();
        Reservation reservation = (resource.getType() == ResourceType.ROOM)
                ? Reservation.createApproved(user, resource, startAt, endAt, trimmedPurpose)
                : Reservation.createPending(user, resource, startAt, endAt, trimmedPurpose);

        Reservation saved = reservationRepo.save(reservation);
        return ReservationDto.from(saved);
    }
}