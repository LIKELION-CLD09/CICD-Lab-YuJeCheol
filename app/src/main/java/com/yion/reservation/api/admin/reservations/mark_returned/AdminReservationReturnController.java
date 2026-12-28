package com.yion.reservation.api.admin.reservations.mark_returned;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.reservations.dto.AdminReservationDto;
import com.yion.reservation.global.http.ApiResponse;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 반납 완료 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 예약", description = "관리자용 예약 승인 및 운영 처리 API")
@SecurityRequirement(name = "bearerAuth")
public class AdminReservationReturnController {

    private final AdminReservationReturnService adminReservationReturnService;

    /**
     * 이용 및 반납 완료 처리 ({@code ADMIN} 전용)
     */
    @Operation(summary = "반납 완료 처리")
    @PatchMapping("/api/v1/admin/reservations/{reservationId}/return")
    public ApiResponse<AdminReservationDto> markReturned(
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId
    ) {
        return ApiResponse.ok(adminReservationReturnService.markReturned(reservationId));
    }
}
