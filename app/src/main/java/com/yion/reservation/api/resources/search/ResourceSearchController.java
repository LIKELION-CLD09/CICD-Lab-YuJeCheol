package com.yion.reservation.api.resources.search;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.resources.search.dto.ResourceSearchInput;
import com.yion.reservation.api.resources.search.dto.ResourceSearchDto;
import com.yion.reservation.global.http.ApiResponse;
import com.yion.reservation.global.pagination.OffsetPage;
import com.yion.reservation.global.security.auth_user.AuthUser;
import com.yion.reservation.global.security.auth_user.AuthUserPrincipal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 공유 자원 목록 조회 컨트롤러
 */
@Tag(name = "자원 조회", description = "회의실 및 공용 장비 조회 API")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequiredArgsConstructor
public class ResourceSearchController {

    private final ResourceSearchService resourceSearchService;

    /**
     * 공유 자원 목록 조건 필터·페이징 조회 ({@code USER}, {@code ADMIN})
     */
    @Operation(
            summary = "자원 목록 조회",
            description = "유형, 상태, 키워드, 최소 수용 인원으로 자원을 검색하고 페이징합니다."
    )
    @GetMapping("/api/v1/resources")
    public ApiResponse<OffsetPage<ResourceSearchDto>> search(
            @AuthUser @Parameter(hidden = true) AuthUserPrincipal authUser,
            @Valid @ParameterObject ResourceSearchInput input,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            @ParameterObject Pageable pageable
    ) {
        return ApiResponse.ok(resourceSearchService.search(input, pageable, authUser.isAdmin()));
    }
}
