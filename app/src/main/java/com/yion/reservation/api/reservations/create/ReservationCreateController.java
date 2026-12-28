package com.yion.reservation.api.reservations.create;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.reservations.create.dto.ReservationCreateInput;
import com.yion.reservation.api.reservations.dto.ReservationDto;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 예약 신청 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "예약", description = "예약 조회 및 신청 API")
@SecurityRequirement(name = "bearerAuth")
public class ReservationCreateController {

    private final ReservationCreateService reservationCreateService;

    /**
     * 회의실/공용 장비 예약 신청 ({@code USER} 전용, 201 Created)
     */
    @Operation(
            summary = "예약 신청",
            description = "회의실은 즉시 승인되고, 공용 장비는 관리자 승인 대기 상태로 생성됩니다."
    )
    @PostMapping("/api/v1/reservations")
    public ResponseEntity<ApiResponse<ReservationDto>> create(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Valid @RequestBody ReservationCreateInput input
    ) {
        return ApiResponse.created(reservationCreateService.create(authUser, input));
    }
}
