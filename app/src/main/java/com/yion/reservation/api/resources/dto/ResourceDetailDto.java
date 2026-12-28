package com.yion.reservation.api.resources.dto;

import com.yion.reservation.domain.resource.Equipment;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceStatus;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.domain.resource.Room;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 일반 자원 상세 조회 응답 DTO ({@code type}에 따라 {@code room} 또는 {@code equipment} 중 하나만 값 보유)
 */
@Getter
@AllArgsConstructor
@Schema(description = "일반 사용자용 자원 상세 응답")
public class ResourceDetailDto {

    @Schema(description = "자원 ID", example = "1")
    private final Long id;
    @Schema(description = "자원 이름", example = "회의실 A")
    private final String name;
    @Schema(description = "자원 유형", example = "ROOM")
    private final ResourceType type;
    @Schema(description = "자원 설명", example = "6인용 소회의실")
    private final String description;
    @Schema(description = "보유 위치", example = "3층 301호")
    private final String location;
    @Schema(description = "자원 상태", example = "AVAILABLE")
    private final ResourceStatus status;
    @Schema(description = "회의실 상세 정보. ROOM인 경우에만 값이 있습니다.")
    private final RoomDetailDto room;
    @Schema(description = "공용 장비 상세 정보. EQUIPMENT인 경우에만 값이 있습니다.")
    private final EquipmentDetailDto equipment;

    /**
     * 회의실({@code ROOM}) 자원 엔티티를 일반 조회 응답 DTO로 변환
     */
    public static ResourceDetailDto fromRoom(Resource resource, Room room) {
        return new ResourceDetailDto(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getDescription(),
                resource.getLocation(),
                resource.getStatus(),
                new RoomDetailDto(room.getCapacity(), room.getAmenities()),
                null
        );
    }

    /**
     * 공용 장비({@code EQUIPMENT}) 자원 엔티티를 일반 조회 응답 DTO로 변환
     */
    public static ResourceDetailDto fromEquipment(Resource resource, Equipment equipment) {
        return new ResourceDetailDto(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getDescription(),
                resource.getLocation(),
                resource.getStatus(),
                null,
                new EquipmentDetailDto(
                        equipment.getCategory(),
                        equipment.getModelName(),
                        equipment.getAssetTag(),
                        equipment.getSerialNumber()
                )
        );
    }

    /**
     * 회의실 전용 상세 응답 DTO
     */
    @Getter
    @AllArgsConstructor
    @Schema(description = "회의실 상세 정보")
    public static class RoomDetailDto {
        @Schema(description = "수용 인원", example = "6")
        private final int capacity;
        @Schema(description = "편의 시설", example = "화이트보드, 모니터")
        private final String amenities;
    }

    /**
     * 공용 장비 전용 상세 응답 DTO
     */
    @Getter
    @AllArgsConstructor
    @Schema(description = "공용 장비 상세 정보")
    public static class EquipmentDetailDto {
        @Schema(description = "장비 분류", example = "LAPTOP")
        private final String category;
        @Schema(description = "모델명", example = "MacBook Pro 14")
        private final String modelName;
        @Schema(description = "관리 번호", example = "EQ-LP-001")
        private final String assetTag;
        @Schema(description = "시리얼 번호", example = "SN-MBP-0001")
        private final String serialNumber;
    }
}
