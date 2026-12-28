package com.yion.reservation.api.admin.resources.update;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.resources.dto.AdminResourceDetailDto;
import com.yion.reservation.api.admin.resources.update.dto.ResourceUpdateInput;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 수정 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 자원", description = "관리자용 회의실 및 공용 장비 관리 API")
@SecurityRequirement(name = "bearerAuth")
public class ResourceUpdateController {

    private final ResourceUpdateService resourceUpdateService;

    /**
     * 공유 자원 정보 부분 수정
     */
    @Operation(summary = "자원 수정")
    @PatchMapping("/api/v1/admin/resources/{resourceId}")
    public ApiResponse<AdminResourceDetailDto> update(
            @Parameter(description = "자원 ID", example = "1") @PathVariable Long resourceId,
            @Valid @RequestBody ResourceUpdateInput input
    ) {
        return ApiResponse.ok(resourceUpdateService.update(resourceId, input));
    }
}
