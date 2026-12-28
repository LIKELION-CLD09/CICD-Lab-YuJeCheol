package com.yion.reservation.api.admin.resources.deactivate;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.resources.deactivate.dto.ResourceDeactivateInput;
import com.yion.reservation.global.http.ApiResponse;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 비활성화 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 자원", description = "관리자용 회의실 및 공용 장비 관리 API")
@SecurityRequirement(name = "bearerAuth")
public class ResourceDeactivateController {

    private final ResourceDeactivateService resourceDeactivateService;

    /**
     * 공유 자원 비활성화(소프트 삭제) 처리
     */
    @Operation(summary = "자원 비활성화", description = "자원을 소프트 삭제합니다. 미래 예약이 있으면 force 정책이 적용됩니다.")
    @PatchMapping("/api/v1/admin/resources/{resourceId}/deactivate")
    public ApiResponse<LocalDateTime> deactivate(
            @Parameter(description = "자원 ID", example = "1") @PathVariable Long resourceId,
            @RequestBody(required = false) ResourceDeactivateInput input
    ) {
        return ApiResponse.ok(resourceDeactivateService.deactivate(resourceId, input));
    }
}
