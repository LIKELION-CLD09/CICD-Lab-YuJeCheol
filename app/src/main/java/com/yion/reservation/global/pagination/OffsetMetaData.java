package com.yion.reservation.global.pagination;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 오프셋 기반 페이징 메타데이터 DTO
 */
@Getter
@AllArgsConstructor
@Schema(description = "오프셋 페이징 메타데이터")
public class OffsetMetaData {

    @Schema(description = "현재 offset", example = "0")
    private final long offset;
    @Schema(description = "페이지 크기", example = "20")
    private final int pageSize;
    @Schema(description = "현재 페이지 번호", example = "0")
    private final int pageNumber;
    @Schema(description = "현재 페이지 항목 수", example = "6")
    private final int itemCount;
    @Schema(description = "전체 항목 수", example = "42")
    private final long totalItemCount;
    @Schema(description = "전체 페이지 수", example = "3")
    private final int totalPageCount;
    @Schema(description = "첫 페이지 여부", example = "true")
    private final boolean isFirst;
    @Schema(description = "마지막 페이지 여부", example = "false")
    private final boolean isLast;

    /**
     * Spring Data {@link Page} 객체에서 페이징 메타데이터 생성
     */
    public static <T> OffsetMetaData from(Page<T> page) {
        Pageable pageable = page.getPageable();
        return new OffsetMetaData(
                pageable.isPaged() ? pageable.getOffset() : 0L,
                page.getSize(),
                page.getNumber(),
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
