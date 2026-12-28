package com.yion.reservation.api.admin.resources.deactivate.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 자원 비활성화 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "자원 비활성화 요청")
public class ResourceDeactivateInput {

    @Schema(description = "미래 예약을 강제로 반려할지 여부", example = "false")
    private boolean force = false;

    @Schema(description = "강제 비활성화 사유", example = "자원 폐기")
    private String reason;
}
