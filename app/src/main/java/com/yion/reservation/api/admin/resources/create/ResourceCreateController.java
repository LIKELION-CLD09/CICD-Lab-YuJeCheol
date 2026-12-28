package com.yion.reservation.api.admin.resources.create;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yion.reservation.api.admin.resources.create.dto.ResourceCreateInput;
import com.yion.reservation.api.admin.resources.dto.AdminResourceDetailDto;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 등록 컨트롤러
 */
@RestController
@RequiredArgsConstructor
@Tag(name = "관리자 - 자원", description = "관리자용 회의실 및 공용 장비 관리 API")
@SecurityRequirement(name = "bearerAuth")
public class ResourceCreateController {

    private final ResourceCreateService resourceCreateService;

    /**
     * 신규 공유 자원(회의실/공용 장비) 등록 (201 Created)
     */
    @Operation(summary = "자원 등록", description = "회의실 또는 공용 장비를 등록합니다.")
    @PostMapping("/api/v1/admin/resources")
    public ResponseEntity<ApiResponse<AdminResourceDetailDto>> create(
            @Valid @RequestBody ResourceCreateInput input
    ) {
        return ApiResponse.created(resourceCreateService.create(input));
    }
}
