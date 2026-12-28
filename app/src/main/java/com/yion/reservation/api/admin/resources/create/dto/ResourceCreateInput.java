package com.yion.reservation.api.admin.resources.create.dto;

import com.yion.reservation.domain.resource.ResourceType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 자원 등록 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "관리자 자원 등록 요청")
public class ResourceCreateInput {

    @Schema(description = "자원 이름", example = "회의실 A")
    @NotBlank(message = "자원 이름은 필수입니다.")
    @Size(max = 100, message = "자원 이름은 100자 이하여야 합니다.")
    private String name;

    @Schema(description = "자원 유형", example = "ROOM")
    @NotNull(message = "자원 유형은 필수입니다.")
    private ResourceType type;

    @Schema(description = "자원 설명", example = "6인용 소회의실")
    private String description;

    @Schema(description = "보유 위치", example = "3층 301호")
    @NotBlank(message = "보유 위치는 필수입니다.")
    @Size(max = 100, message = "보유 위치는 100자 이하여야 합니다.")
    private String location;

    @Valid
    private RoomInput room;

    @Valid
    private EquipmentInput equipment;

    /**
     * 회의실({@code ROOM}) 등록 시 필요한 상세 입력 값
     */
    @Getter
    @NoArgsConstructor
    @Schema(description = "회의실 상세 등록 정보")
    public static class RoomInput {

        @Schema(description = "수용 인원", example = "6")
        @NotNull(message = "수용 인원은 필수입니다.")
        @Positive(message = "수용 인원은 1 이상이어야 합니다.")
        private Integer capacity;

        @Schema(description = "편의 시설", example = "화이트보드, 모니터")
        private String amenities;
    }

    /**
     * 공용 장비({@code EQUIPMENT}) 등록 시 필요한 상세 입력 값
     */
    @Getter
    @NoArgsConstructor
    @Schema(description = "공용 장비 상세 등록 정보")
    public static class EquipmentInput {

        @Schema(description = "장비 분류", example = "LAPTOP")
        @NotBlank(message = "장비 분류는 필수입니다.")
        private String category;

        @Schema(description = "모델명", example = "MacBook Pro 14")
        @NotBlank(message = "모델명은 필수입니다.")
        private String modelName;

        @Schema(description = "관리 번호", example = "EQ-LP-001")
        @NotBlank(message = "관리 번호는 필수입니다.")
        private String assetTag;

        @Schema(description = "시리얼 번호", example = "SN-MBP-0001")
        private String serialNumber;
    }
}
