package com.yion.reservation.api.reservations.search.dto;

import java.time.LocalDateTime;

import com.yion.reservation.domain.reservation.ReservationStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 예약 목록 검색 쿼리 파라미터 바인딩 인풋
 */
@Getter
@Setter
@NoArgsConstructor
@Schema(description = "예약 목록 검색 조건")
public class ReservationSearchInput {

    @Schema(description = "예약 상태", example = "APPROVED")
    private ReservationStatus status;

    @Schema(description = "자원 ID", example = "1")
    @Positive(message = "자원 ID는 1 이상이어야 합니다.")
    private Long resourceId;

    @Schema(description = "사용자 ID (관리자 전용)", example = "2")
    @Positive(message = "사용자 ID는 1 이상이어야 합니다.")
    private Long userId;

    @Schema(description = "조회 시작 일시", example = "2026-12-20T00:00:00")
    private LocalDateTime from;

    @Schema(description = "조회 종료 일시", example = "2026-12-31T23:59:59")
    private LocalDateTime to;
}
