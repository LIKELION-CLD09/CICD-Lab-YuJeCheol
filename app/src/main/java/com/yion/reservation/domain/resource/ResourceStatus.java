package com.yion.reservation.domain.resource;

/**
 * 자원 상태
 */
public enum ResourceStatus {
    AVAILABLE,
    MAINTENANCE,
    UNAVAILABLE;

    /**
     * 자원 이용 가능 여부
     * @return boolean
     */
    public boolean isAvailable() {
        return this == AVAILABLE;
    }
}