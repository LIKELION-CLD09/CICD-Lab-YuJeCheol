package com.yion.reservation.api.resources.search.dto;

import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceStatus;
import com.yion.reservation.domain.resource.ResourceType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 공유 자원 목록 조회 응답 DTO (공통 정보 중심)
 */
@Getter
@AllArgsConstructor
@Schema(description = "자원 목록 항목")
public class ResourceSearchDto {

    @Schema(description = "자원 ID", example = "1")
    private final Long id;
    @Schema(description = "자원 이름", example = "회의실 A")
    private final String name;
    @Schema(description = "자원 유형", example = "ROOM")
    private final ResourceType type;
    @Schema(description = "보유 위치", example = "3층 301호")
    private final String location;
    @Schema(description = "자원 상태", example = "AVAILABLE")
    private final ResourceStatus status;

    /**
     * {@link Resource} 엔티티를 목록 요약 DTO로 변환
     */
    public static ResourceSearchDto from(Resource resource) {
        return new ResourceSearchDto(
                resource.getId(),
                resource.getName(),
                resource.getType(),
                resource.getLocation(),
                resource.getStatus()
        );
    }
}
