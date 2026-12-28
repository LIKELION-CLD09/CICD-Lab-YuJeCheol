package com.yion.reservation.api.reservations.create.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 예약 신청 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "예약 신청 요청")
public class ReservationCreateInput {

    @Schema(description = "예약할 자원 ID", example = "1")
    @NotNull(message = "자원 ID는 필수입니다.")
    private Long resourceId;

    @Schema(description = "예약 시작 일시", example = "2026-12-20T10:00:00")
    @NotNull(message = "시작 시각은 필수입니다.")
    private LocalDateTime startAt;

    @Schema(description = "예약 종료 일시", example = "2026-12-20T11:00:00")
    @NotNull(message = "종료 시각은 필수입니다.")
    private LocalDateTime endAt;

    @Schema(description = "사용 목적", example = "팀 회의")
    @NotBlank(message = "사용 목적은 필수입니다.")
    @Size(max = 255, message = "사용 목적은 255자 이하여야 합니다.")
    private String purpose;
}
