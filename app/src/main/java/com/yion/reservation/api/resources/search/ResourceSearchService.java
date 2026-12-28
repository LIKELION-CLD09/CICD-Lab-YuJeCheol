package com.yion.reservation.api.resources.search;

import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.resources.search.dto.ResourceSearchInput;
import com.yion.reservation.api.resources.search.dto.ResourceSearchDto;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.global.pagination.OffsetPage;
import com.yion.reservation.global.security.SecurityExceptions;

import lombok.RequiredArgsConstructor;

/**
 * 공유 자원 목록 검색 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceSearchService {

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "type", "location", "status", "createdAt", "updatedAt");

    private final ResourceRepo resourceRepo;

    /**
     * 권한 및 필터 유효성 검증 후 조건별 자원 목록 페이징 조회
     */
    @Transactional(readOnly = true)
    public OffsetPage<ResourceSearchDto> search(
            ResourceSearchInput input,
            Pageable pageable,
            boolean isAdmin
    ) {
        if (input.isIncludeInactive() && !isAdmin) {
            throw new SecurityExceptions.AccessDeniedException();
        }
        if (input.getMinCapacity() != null && input.getType() == ResourceType.EQUIPMENT) {
            throw new ResourceExceptions.InvalidResourceRequestException(
                    "minCapacity 필터는 EQUIPMENT 유형과 함께 사용할 수 없습니다."
            );
        }
        validateSortFields(pageable);

        String trimmedKeyword = (input.getKeyword() == null || input.getKeyword().isBlank())
                ? null
                : input.getKeyword().trim();

        Page<Resource> page = resourceRepo.searchResources(
                input.isIncludeInactive(),
                input.getType(),
                input.getStatus(),
                trimmedKeyword,
                input.getMinCapacity(),
                pageable
        );

        return OffsetPage.from(page.map(ResourceSearchDto::from));
    }

    /**
     * 허용되지 않은 정렬 필드로 인한 JPA 예외(500) 방지를 위한 화이트리스트 검증
     */
    private void validateSortFields(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_FIELDS.contains(order.getProperty())) {
                throw new ResourceExceptions.InvalidResourceRequestException(
                        "지원하지 않는 정렬 기준입니다: " + order.getProperty()
                );
            }
        });
    }
}