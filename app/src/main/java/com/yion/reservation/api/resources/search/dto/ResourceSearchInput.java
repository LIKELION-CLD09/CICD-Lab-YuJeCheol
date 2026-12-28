package com.yion.reservation.api.resources.search.dto;

import com.yion.reservation.domain.resource.ResourceStatus;
import com.yion.reservation.domain.resource.ResourceType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 공유 자원 목록 검색 쿼리 파라미터 바인딩 인풋
 */
@Schema(description = "자원 목록 검색 조건")
@Getter
@Setter
@NoArgsConstructor
public class ResourceSearchInput {

    @Schema(description = "자원 유형", example = "ROOM")
    private ResourceType type;

    @Schema(description = "자원 상태", example = "AVAILABLE")
    private ResourceStatus status;

    @Schema(description = "이름 또는 위치 검색어", example = "회의실")
    private String keyword;

    @Schema(description = "회의실 최소 수용 인원", example = "6")
    @Positive(message = "최소 수용 인원은 1 이상이어야 합니다.")
    private Integer minCapacity;

    @Schema(description = "비활성 자원 포함 여부", example = "false")
    private boolean includeInactive = false;
}