package com.yion.reservation.api.admin.resources.update.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 자원 수정 요청 인풋 (전달된 필드만 부분 수정)
 */
@Getter
@NoArgsConstructor
@Schema(description = "관리자 자원 수정 요청. 전달된 필드만 수정됩니다.")
public class ResourceUpdateInput {

    @Schema(description = "자원 이름", example = "회의실 A-1")
    @Size(max = 100, message = "자원 이름은 100자 이하여야 합니다.")
    private String name;

    @Schema(description = "자원 설명", example = "변경된 회의실 설명")
    private String description;

    @Schema(description = "보유 위치", example = "3층 302호")
    @Size(max = 100, message = "보유 위치는 100자 이하여야 합니다.")
    private String location;

    @Valid
    private RoomUpdateInput room;

    @Valid
    private EquipmentUpdateInput equipment;

    /**
     * 회의실 상세 수정 입력 값
     */
    @Getter
    @NoArgsConstructor
    @Schema(description = "회의실 상세 수정 정보")
    public static class RoomUpdateInput {

        @Schema(description = "수용 인원", example = "8")
        @Positive(message = "수용 인원은 1 이상이어야 합니다.")
        private Integer capacity;

        @Schema(description = "편의 시설", example = "화이트보드, 모니터, 화상회의 장비")
        private String amenities;
    }

    /**
     * 공용 장비 상세 수정 입력 값
     */
    @Getter
    @NoArgsConstructor
    @Schema(description = "공용 장비 상세 수정 정보")
    public static class EquipmentUpdateInput {
        @Schema(description = "장비 분류", example = "LAPTOP")
        private String category;
        @Schema(description = "모델명", example = "MacBook Pro 14")
        private String modelName;
        @Schema(description = "관리 번호", example = "EQ-LP-001")
        private String assetTag;
        @Schema(description = "시리얼 번호", example = "SN-MBP-0001")
        private String serialNumber;
    }
}
