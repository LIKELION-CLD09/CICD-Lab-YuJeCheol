package com.yion.reservation.domain.resource;

import java.time.LocalDateTime;

import com.yion.reservation.domain.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 공유 자원(회의실·공용 장비) 공통 엔티티 (소프트 삭제 지원)
 */
@Entity
@Table(
        name = "resources",
        indexes = {
                @Index(
                        name = "idx_resources_type_deleted_name",
                        columnList = "type, deleted_at, name"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Resource extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ResourceType type;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "location", nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ResourceStatus status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    private Resource(
            String name,
            ResourceType type,
            String description,
            String location,
            ResourceStatus status
    ) {
        this.name = name;
        this.type = type;
        this.description = description;
        this.location = location;
        this.status = status;
    }

    /**
     * 신규 공유 자원 생성 (초기 상태는 {@code AVAILABLE})
     *
     * @param name        자원 표시 이름
     * @param type        자원 유형 ({@code ROOM}, {@code EQUIPMENT})
     * @param description 상세 설명
     * @param location    층·호실 등 보유 위치
     * @return 생성된 자원 엔티티
     */
    public static Resource create(
            String name,
            ResourceType type,
            String description,
            String location
    ) {
        return new Resource(name, type, description, location, ResourceStatus.AVAILABLE);
    }

    /**
     * 자원 공통 정보 수정
     *
     * @param name        변경할 이름
     * @param description 변경할 상세 설명
     * @param location    변경할 위치
     */
    public void updateCommon(String name, String description, String location) {
        this.name = name;
        this.description = description;
        this.location = location;
    }

    /**
     * 자원 운영 상태 변경
     *
     * @param status 변경할 상태 ({@code AVAILABLE}, {@code MAINTENANCE}, {@code UNAVAILABLE})
     */
    public void changeStatus(ResourceStatus status) {
        this.status = status;
    }

    /**
     * 자원 비활성화(소프트 삭제) 처리
     *
     * @param now 비활성화 처리 시각
     */
    public void softDelete(LocalDateTime now) {
        if (this.deletedAt == null) {
            this.deletedAt = now;
        }
    }

    /**
     * 활성 상태(미삭제) 여부 확인
     *
     * @return {@code deletedAt}이 null이면 true
     */
    public boolean isActive() {
        return this.deletedAt == null;
    }

    /**
     * 신규 예약 가능 여부 확인 (활성 상태이면서 {@code AVAILABLE} 상태여야 함)
     *
     * @return 예약 가능하면 true
     */
    public boolean isAvailableForReservation() {
        return isActive() && this.status.isAvailable();
    }
}