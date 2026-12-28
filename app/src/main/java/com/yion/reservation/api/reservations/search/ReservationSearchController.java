package com.yion.reservation.api.reservations.search;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.api.reservations.search.dto.ReservationSearchInput;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.pagination.OffsetPage;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 예약 목록 조회 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "예약", description = "예약 조회 및 신청 API")
@SecurityRequirement(name = "bearerAuth")
public class ReservationSearchController {

    private final ReservationSearchService reservationSearchService;

    /**
     * 예약 목록 조건 필터·페이징 조회 (일반 사용자는 본인 예약만, {@code ADMIN}은 전체 조회)
     */
    @GetMapping("/api/v1/reservations")
    @Operation(
            summary = "예약 목록 조회",
            description = "일반 사용자는 본인 예약만 조회하고, 관리자는 전체 예약을 조회합니다."
    )
    public ApiResponse<OffsetPage<ReservationDto>> search(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Valid @ParameterObject ReservationSearchInput input,
            @PageableDefault(size = 20, sort = "startAt", direction = Sort.Direction.DESC)
            @ParameterObject Pageable pageable
    ) {
        return ApiResponse.ok(reservationSearchService.search(authUser, input, pageable));
    }
}
