package com.yion.reservation.api.reservations.cancel;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 본인 예약 취소 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "예약", description = "예약 조회 및 신청 API")
@SecurityRequirement(name = "bearerAuth")
public class ReservationCancelController {

    private final ReservationCancelService reservationCancelService;

    /**
     * 본인 예약 취소 ({@code USER} 전용)
     */
    @Operation(summary = "본인 예약 취소", description = "시작 전 상태인 본인의 예약을 취소합니다.")
    @PatchMapping("/api/v1/reservations/{reservationId}/cancel")
    public ApiResponse<ReservationDto> cancel(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId
    ) {
        return ApiResponse.ok(reservationCancelService.cancel(authUser, reservationId));
    }
}
