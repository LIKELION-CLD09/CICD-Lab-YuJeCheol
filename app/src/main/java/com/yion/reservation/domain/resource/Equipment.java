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
 * 공용 장비 엔티티 ({@code resources}와 1:1 식별 관계)
 */
@Entity
@Table(name = "equipments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Equipment extends BaseEntity {

    @Id
    @Column(name = "resource_id")
    private Long resourceId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "resource_id")
    private Resource resource;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "model_name", nullable = false)
    private String modelName;

    @Column(name = "asset_tag", nullable = false, unique = true)
    private String assetTag;

    @Column(name = "serial_number", unique = true)
    private String serialNumber;

    private Equipment(
            Resource resource,
            String category,
            String modelName,
            String assetTag,
            String serialNumber
    ) {
        this.resource = resource;
        this.category = category;
        this.modelName = modelName;
        this.assetTag = assetTag;
        this.serialNumber = normalizeSerialNumber(serialNumber);
    }

    /**
     * 공용 장비 생성
     *
     * @param resource     영속화된 부모 {@code Resource} 엔티티
     * @param category     장비 분류
     * @param modelName    모델명
     * @param assetTag     관리 번호 (전체 장비 기준 유일)
     * @param serialNumber 시리얼 번호 (빈 문자열은 null 정규화, 입력 시 유일)
     * @return 생성된 공용 장비 엔티티
     */
    public static Equipment create(
            Resource resource,
            String category,
            String modelName,
            String assetTag,
            String serialNumber
    ) {
        return new Equipment(resource, category, modelName, assetTag, serialNumber);
    }

    /**
     * 공용 장비 수정
     *
     * @param category     변경할 장비 분류
     * @param modelName    변경할 모델명
     * @param assetTag     변경할 관리 번호
     * @param serialNumber 변경할 시리얼 번호 (빈 문자열은 null 정규화)
     */
    public void update(String category, String modelName, String assetTag, String serialNumber) {
        this.category = category;
        this.modelName = modelName;
        this.assetTag = assetTag;
        this.serialNumber = normalizeSerialNumber(serialNumber);
    }

    /**
     * {@code serialNumber}가 빈 문자열이거나 공백이면 저장 전 {@code null}로 정규화
     *
     * @param raw 입력된 시리얼 번호
     * @return 공백 제거된 시리얼 번호 또는 {@code null}
     */
    public static String normalizeSerialNumber(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return raw.trim();
    }
}