package com.yion.reservation.api.reservations.dto;

import java.time.LocalDateTime;

import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationStatus;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 일반 사용자용 예약 상세/신청 응답 DTO
 */
@Getter
@AllArgsConstructor
@Schema(description = "일반 사용자용 예약 응답")
public class ReservationDto {

    @Schema(description = "예약 ID", example = "1")
    private final Long id;
    @Schema(description = "자원 ID", example = "1")
    private final Long resourceId;
    @Schema(description = "자원 이름", example = "회의실 A")
    private final String resourceName;
    @Schema(description = "자원 유형", example = "ROOM")
    private final ResourceType resourceType;
    @Schema(description = "자원 위치", example = "3층 301호")
    private final String resourceLocation;
    @Schema(description = "예약 시작 일시", example = "2026-12-20T10:00:00")
    private final LocalDateTime startAt;
    @Schema(description = "예약 종료 일시", example = "2026-12-20T11:00:00")
    private final LocalDateTime endAt;
    @Schema(description = "사용 목적", example = "팀 회의")
    private final String purpose;
    @Schema(description = "예약 상태", example = "APPROVED")
    private final ReservationStatus status;
    @Schema(description = "반려 사유", example = "시설 점검")
    private final String rejectionReason;
    @Schema(description = "생성 일시", example = "2026-12-13T09:00:00")
    private final LocalDateTime createdAt;

    /**
     * {@link Reservation} 엔티티를 사용자용 응답 DTO로 변환
     */
    public static ReservationDto from(Reservation reservation) {
        Resource resource = reservation.getResource();
        return new ReservationDto(
                reservation.getId(),
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getLocation(),
                reservation.getStartAt(),
                reservation.getEndAt(),
                reservation.getPurpose(),
                reservation.getStatus(),
                reservation.getRejectionReason(),
                reservation.getCreatedAt()
        );
    }
}
