package com.yion.reservation.domain.resource;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 공용 장비 레포지토리
 */
public interface EquipmentRepo extends JpaRepository<Equipment, Long> {

    /**
     * 장비 관리 번호({@code asset_tag}) 중복 여부 확인 (비활성 장비 포함 전체 기준)
     */
    boolean existsByAssetTag(String assetTag);

    /**
     * 자기 자신을 제외한 장비 중 관리 번호({@code asset_tag}) 중복 여부 확인
     */
    boolean existsByAssetTagAndResourceIdNot(String assetTag, Long resourceId);

    /**
     * 장비 시리얼 번호({@code serial_number}) 중복 여부 확인 (비활성 장비 포함 전체 기준)
     */
    boolean existsBySerialNumber(String serialNumber);

    /**
     * 자기 자신을 제외한 장비 중 시리얼 번호({@code serial_number}) 중복 여부 확인
     */
    boolean existsBySerialNumberAndResourceIdNot(String serialNumber, Long resourceId);
}