package com.yion.reservation.api.admin.reservations.reject.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 예약 반려 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "예약 반려 요청")
public class ReservationRejectInput {

    @Schema(description = "반려 사유", example = "해당 시간에 시설 점검이 예정되어 있습니다.")
    @NotBlank(message = "반려 사유는 필수입니다.")
    private String reason;
}
