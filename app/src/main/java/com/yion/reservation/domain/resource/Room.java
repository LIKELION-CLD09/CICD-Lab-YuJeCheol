package com.yion.reservation.domain.resource;

import com.yion.reservation.domain.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회의실 상세 정보 엔티티 ({@code resources}와 1:1 식별 관계)
 */
@Entity
@Table(name = "rooms")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Room extends BaseEntity {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "amenities", columnDefinition = "TEXT")
    private String amenities;

    private Room(Resource resource, int capacity, String amenities) {
        this.resource = resource;
        this.capacity = capacity;
        this.amenities = amenities;
    }

    /**
     * 회의실 상세 정보 생성
     *
     * @param resource  영속화된 부모 {@code Resource} 엔티티
     * @param capacity  수용 인원 (0 초과)
     * @param amenities 구비 비품 정보
     * @return 생성된 회의실 엔티티
     */
    public static Room create(Resource resource, int capacity, String amenities) {
        return new Room(resource, capacity, amenities);
    }

    /**
     * 회의실 상세 정보 수정
     *
     * @param capacity  변경할 수용 인원
     * @param amenities 변경할 구비 비품 정보
     */
    public void update(int capacity, String amenities) {
        this.capacity = capacity;
        this.amenities = amenities;
    }
}