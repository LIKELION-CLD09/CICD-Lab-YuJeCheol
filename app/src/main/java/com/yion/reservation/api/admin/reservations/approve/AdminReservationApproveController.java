package com.yion.reservation.api.admin.reservations.approve;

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
 * 관리자 예약 승인 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 예약", description = "관리자용 예약 승인 및 운영 처리 API")
@SecurityRequirement(name = "bearerAuth")
public class AdminReservationApproveController {

    private final AdminReservationApproveService adminReservationApproveService;

    /**
     * 승인 대기 장비 예약 승인 ({@code ADMIN} 전용)
     */
    @Operation(summary = "예약 승인", description = "승인 대기 중인 장비 예약을 승인합니다.")
    @PatchMapping("/api/v1/admin/reservations/{reservationId}/approve")
    public ApiResponse<AdminReservationDto> approve(
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId
    ) {
        return ApiResponse.ok(adminReservationApproveService.approve(reservationId));
    }
}
