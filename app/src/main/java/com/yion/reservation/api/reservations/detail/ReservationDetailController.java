package com.yion.reservation.api.reservations.detail;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 예약 상세 조회 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "예약", description = "예약 조회 및 신청 API")
@SecurityRequirement(name = "bearerAuth")
public class ReservationDetailController {

    private final ReservationDetailService reservationDetailService;

    /**
     * 예약 단건 상세 조회 (본인 또는 {@code ADMIN})
     */
    @GetMapping("/api/v1/reservations/{reservationId}")
    @Operation(summary = "예약 상세 조회")
    public ApiResponse<ReservationDto> getDetail(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId
    ) {
        return ApiResponse.ok(reservationDetailService.getDetail(authUser, reservationId));
    }
}
