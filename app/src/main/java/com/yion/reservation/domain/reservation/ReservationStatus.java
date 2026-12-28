package com.yion.reservation.domain.reservation;

/**
 * 예약 상태
 */
public enum ReservationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    CANCELLED,
    RETURNED,
    NO_SHOW;

    /**
     * 시간 중복 검사 및 자원 상태 변경 차단 대상이 되는 유효 예약 여부
     *
     * @return PENDING 또는 APPROVED 상태이면 true
     */
    public boolean isActiveConflictTarget() {
        return this == PENDING || this == APPROVED;
    }

    /**
     * 추가 상태 전이가 불가능한 최종 종료 상태 여부
     *
     * @return REJECTED, CANCELLED, RETURNED, NO_SHOW 상태이면 true
     */
    public boolean isTerminal() {
        return this == REJECTED || this == CANCELLED || this == RETURNED || this == NO_SHOW;
    }
}
