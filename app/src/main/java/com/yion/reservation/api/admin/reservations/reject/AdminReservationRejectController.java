package com.yion.reservation.api.admin.reservations.reject;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.reservations.dto.AdminReservationDto;
import com.yion.reservation.api.admin.reservations.reject.dto.ReservationRejectInput;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 예약 반려 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 예약", description = "관리자용 예약 승인 및 운영 처리 API")
@SecurityRequirement(name = "bearerAuth")
public class AdminReservationRejectController {

    private final AdminReservationRejectService adminReservationRejectService;

    /**
     * 예약 반려 처리 ({@code ADMIN} 전용, 반려 사유 필수)
     */
    @Operation(summary = "예약 반려", description = "예약을 반려합니다. 반려 사유는 필수입니다.")
    @PatchMapping("/api/v1/admin/reservations/{reservationId}/reject")
    public ApiResponse<AdminReservationDto> reject(
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId,
            @Valid @RequestBody ReservationRejectInput input
    ) {
        return ApiResponse.ok(adminReservationRejectService.reject(reservationId, input));
    }
}
