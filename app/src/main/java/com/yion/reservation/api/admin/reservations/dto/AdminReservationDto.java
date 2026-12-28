package com.yion.reservation.api.admin.reservations.dto;

import java.time.LocalDateTime;

import com.yion.reservation.domain.reservation.Reservation;
import com.yion.reservation.domain.reservation.ReservationStatus;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.domain.user.User;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 관리자 전용 예약 처리/조회 응답 DTO (신청자 정보 및 수정 시각 포함)
 */
@Getter
@AllArgsConstructor
@Schema(description = "관리자용 예약 응답")
public class AdminReservationDto {

    @Schema(description = "예약 ID", example = "1")
    private final Long id;
    @Schema(description = "예약자 ID", example = "2")
    private final Long userId;
    @Schema(description = "예약자 이름", example = "홍길동")
    private final String userName;
    @Schema(description = "예약자 이메일", example = "user1@yion.com")
    private final String userEmail;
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
    @Schema(description = "예약 상태", example = "PENDING")
    private final ReservationStatus status;
    @Schema(description = "반려 사유", example = "시설 점검")
    private final String rejectionReason;
    @Schema(description = "생성 일시", example = "2026-12-13T09:00:00")
    private final LocalDateTime createdAt;
    @Schema(description = "수정 일시", example = "2026-12-13T09:10:00")
    private final LocalDateTime updatedAt;

    /**
     * {@link Reservation} 엔티티를 관리자용 응답 DTO로 변환
     */
    public static AdminReservationDto from(Reservation reservation) {
        User user = reservation.getUser();
        Resource resource = reservation.getResource();
        return new AdminReservationDto(
                reservation.getId(),
                user.getId(),
                user.getName(),
                user.getEmail(),
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getLocation(),
                reservation.getStartAt(),
                reservation.getEndAt(),
                reservation.getPurpose(),
                reservation.getStatus(),
                reservation.getRejectionReason(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }
}
