package com.yion.reservation.api.admin.resources.change_status;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.resources.change_status.dto.ResourceStatusChangeInput;
import com.yion.reservation.domain.resource.ResourceStatus;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 상태 변경 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 자원", description = "관리자용 회의실 및 공용 장비 관리 API")
@SecurityRequirement(name = "bearerAuth")
public class ResourceStatusChangeController {

    private final ResourceStatusChangeService resourceStatusChangeService;

    /**
     * 자원 운영 상태 변경 ({@code AVAILABLE}, {@code MAINTENANCE}, {@code UNAVAILABLE})
     */
    @Operation(summary = "자원 상태 변경", description = "자원의 운영 상태를 변경합니다. 미래 예약이 있으면 force 정책이 적용됩니다.")
    @PatchMapping("/api/v1/admin/resources/{resourceId}/status")
    public ApiResponse<ResourceStatus> changeStatus(
            @Parameter(description = "자원 ID", example = "1") @PathVariable Long resourceId,
            @Valid @RequestBody ResourceStatusChangeInput input
    ) {
        return ApiResponse.ok(resourceStatusChangeService.changeStatus(resourceId, input));
    }
}
