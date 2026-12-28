package com.yion.reservation.api.resources.detail;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.resources.dto.ResourceDetailDto;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import lombok.RequiredArgsConstructor;

/**
 * 공유 자원 상세 조회 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "자원 조회", description = "회의실 및 공용 장비 조회 API")
@SecurityRequirement(name = "bearerAuth")
public class ResourceDetailController {

    private final ResourceDetailService resourceDetailService;

    /**
     * 공유 자원 단건 상세 조회 ({@code USER}, {@code ADMIN})
     */
    @GetMapping("/api/v1/resources/{resourceId}")
    @Operation(summary = "자원 상세 조회")
    public ApiResponse<ResourceDetailDto> getDetail(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Parameter(description = "자원 ID", example = "1") @PathVariable Long resourceId
    ) {
        return ApiResponse.ok(resourceDetailService.getDetail(resourceId, authUser.isAdmin()));
    }
}
