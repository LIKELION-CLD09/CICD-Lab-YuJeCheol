package com.yion.reservation.api.admin.resources.change_status.dto;

import com.yion.reservation.domain.resource.ResourceStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 관리자 자원 상태 변경 요청 인풋
 */
@Getter
@NoArgsConstructor
@Schema(description = "자원 상태 변경 요청")
public class ResourceStatusChangeInput {

    @Schema(description = "변경할 상태", example = "MAINTENANCE")
    @NotNull(message = "변경할 자원 상태는 필수입니다.")
    private ResourceStatus status;

    @Schema(description = "미래 예약을 강제로 반려할지 여부", example = "false")
    private boolean force = false;

    @Schema(description = "강제 변경 사유", example = "시설 정기 점검")
    private String reason;
}
