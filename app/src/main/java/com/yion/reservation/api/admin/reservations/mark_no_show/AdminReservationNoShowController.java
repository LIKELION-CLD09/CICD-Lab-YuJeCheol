package com.yion.reservation.api.admin.reservations.mark_no_show;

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
 * 관리자 노쇼 처리 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 예약", description = "관리자용 예약 승인 및 운영 처리 API")
@SecurityRequirement(name = "bearerAuth")
public class AdminReservationNoShowController {

    private final AdminReservationNoShowService adminReservationNoShowService;

    /**
     * 미방문(노쇼) 처리 ({@code ADMIN} 전용)
     */
    @Operation(summary = "노쇼 처리", description = "예약 시작 15분 후 방문하지 않은 예약을 노쇼 처리합니다.")
    @PatchMapping("/api/v1/admin/reservations/{reservationId}/no-show")
    public ApiResponse<AdminReservationDto> markNoShow(
            @Parameter(description = "예약 ID", example = "1") @PathVariable Long reservationId
    ) {
        return ApiResponse.ok(adminReservationNoShowService.markNoShow(reservationId));
    }
}
