package com.yion.reservation.domain.reservation;

import java.time.LocalDateTime;

import com.yion.reservation.domain.base.BaseEntity;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회의실·공용 장비 예약 엔티티 (예약 시간은 반개구간 {@code [startAt, endAt)} 기준)
 */
@Entity
@Table(
        name = "reservations",
        indexes = {
                @Index(
                        name = "idx_reservations_resource_status_time",
                        columnList = "resource_id, status, start_at, end_at"
                ),
                @Index(
                        name = "idx_reservations_user_start",
                        columnList = "user_id, start_at"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_id", nullable = false)
    private Resource resource;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "purpose", nullable = false)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    private Reservation(
            User user,
            Resource resource,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String purpose,
            ReservationStatus status
    ) {
        this.user = user;
        this.resource = resource;
        this.startAt = startAt;
        this.endAt = endAt;
        this.purpose = purpose;
        this.status = status;
    }

    /**
     * 즉시 확정({@code APPROVED}) 상태 예약 생성 (회의실 예약용)
     *
     * @param user     예약 신청자
     * @param resource 예약 대상 자원
     * @param startAt  이용 시작 시각
     * @param endAt    이용 종료 시각
     * @param purpose  사용 목적
     * @return 생성된 확정 예약 엔티티
     */
    public static Reservation createApproved(
            User user,
            Resource resource,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String purpose
    ) {
        return new Reservation(user, resource, startAt, endAt, purpose, ReservationStatus.APPROVED);
    }

    /**
     * 승인 대기({@code PENDING}) 상태 예약 생성 (공용 장비 예약용)
     *
     * @param user     예약 신청자
     * @param resource 예약 대상 자원
     * @param startAt  이용 시작 시각
     * @param endAt    이용 종료 시각
     * @param purpose  사용 목적
     * @return 생성된 대기 예약 엔티티
     */
    public static Reservation createPending(
            User user,
            Resource resource,
            LocalDateTime startAt,
            LocalDateTime endAt,
            String purpose
    ) {
        return new Reservation(user, resource, startAt, endAt, purpose, ReservationStatus.PENDING);
    }

    /**
     * 예약 신청자 본인 여부 확인
     *
     * @param userId 비교할 사용자 ID
     * @return 본인의 예약이면 true
     */
    public boolean isOwnedBy(Long userId) {
        return this.user.getId().equals(userId);
    }

    /**
     * 특정 시각 기준 현재 이용 중({@code APPROVED} &amp;&amp; {@code startAt <= now < endAt}) 여부 확인
     *
     * @param now 비교 기준 시각
     * @return 현재 이용 중이면 true
     */
    public boolean isInUseAt(LocalDateTime now) {
        return this.status == ReservationStatus.APPROVED
                && !this.startAt.isAfter(now)
                && this.endAt.isAfter(now);
    }

    /**
     * 예약 승인 처리 ({@code APPROVED})
     */
    public void approve() {
        this.status = ReservationStatus.APPROVED;
    }

    /**
     * 관리자 반려 처리 ({@code REJECTED})
     *
     * @param reason 반려 사유 (필수)
     */
    public void reject(String reason) {
        this.status = ReservationStatus.REJECTED;
        this.rejectionReason = reason;
    }

    /**
     * 신청자 본인 취소 처리 ({@code CANCELLED})
     */
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    /**
     * 이용 및 반납 완료 처리 ({@code RETURNED})
     */
    public void markReturned() {
        this.status = ReservationStatus.RETURNED;
    }

    /**
     * 미방문(노쇼) 처리 ({@code NO_SHOW})
     */
    public void markNoShow() {
        this.status = ReservationStatus.NO_SHOW;
    }
}