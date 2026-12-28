package com.yion.reservation.api.reservations.search;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.api.reservations.search.dto.ReservationSearchInput;
import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationExceptions;
import com.yion.reservation.domain.reservation.ReservationRepo;
import com.yion.reservation.global.pagination.OffsetPage;
import com.yion.reservation.global.security.SecurityExceptions;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 예약 목록 검색 서비스
 */
@Service
@RequiredArgsConstructor
public class ReservationSearchService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "startAt", "endAt", "status", "createdAt", "updatedAt");

    private final ReservationRepo reservationRepo;

    /**
     * 권한·기간·정렬 검증 후 예약 목록 페이징 조회 (일반 사용자는 본인 예약만 조회)
     */
    @Transactional(readOnly = true)
    public OffsetPage<ReservationDto> search(
            AuthUserPrincipal authUser,
            ReservationSearchInput input,
            Pageable pageable
    ) {
        if (input.getUserId() != null && !authUser.isAdmin()) {
            throw new SecurityExceptions.AccessDeniedException();
        }

        LocalDateTime from = (input.getFrom() != null) ? input.getFrom().truncatedTo(ChronoUnit.SECONDS) : null;
        LocalDateTime to = (input.getTo() != null) ? input.getTo().truncatedTo(ChronoUnit.SECONDS) : null;

        if (from != null && to != null && from.isAfter(to)) {
            throw new ReservationExceptions.InvalidReservationTimeException(
                    "조회 시작 시각(from)은 종료 시각(to)보다 늦을 수 없습니다."
            );
        }

        validateSortFields(pageable);

        Long targetUserId = authUser.isAdmin() ? input.getUserId() : authUser.userId();

        Page<Reservation> page = reservationRepo.searchReservations(
                targetUserId,
                input.getResourceId(),
                input.getStatus(),
                from,
                to,
                pageable
        );

        return OffsetPage.from(page.map(ReservationDto::from));
    }

    /**
     * 허용되지 않은 정렬 필드로 인한 JPA 예외(500) 방지를 위한 화이트리스트 검증
     */
    private void validateSortFields(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new ReservationExceptions.InvalidReservationTimeException(
                        "지원하지 않는 정렬 기준입니다: " + order.getProperty()
                );
            }
        });
    }
}