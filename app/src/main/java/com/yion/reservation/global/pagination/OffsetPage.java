package com.yion.reservation.global.pagination;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 오프셋 기반 페이징 응답 래퍼
 */
@Getter
@AllArgsConstructor
@Schema(description = "오프셋 기반 페이징 응답")
public class OffsetPage<T> {

    @Schema(description = "페이징 메타데이터")
    private final OffsetMetaData metaData;
    @Schema(description = "현재 페이지 데이터")
    private final List<T> items;

    /**
     * Spring Data {@link Page}를 {@link OffsetPage}로 변환
     */
    public static <T> OffsetPage<T> from(Page<T> page) {
        return new OffsetPage<>(OffsetMetaData.from(page), page.getContent());
    }
}
