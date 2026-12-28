package com.yion.reservation.global.http;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 공통 API 응답 ({@code code}, {@code message}, {@code data})
 */
@Getter
@AllArgsConstructor
@Schema(description = "공통 API 응답 봉투")
public class ApiResponse<T> {

    @Schema(description = "응답 코드", example = "OK")
    private final String code;
    @Schema(description = "응답 메시지", example = "요청이 성공했습니다.")
    private final String message;
    @Schema(description = "응답 데이터")
    private final T data;

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>("OK", "요청이 성공했습니다.", data);
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>("OK", message, data);
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>("OK", "요청이 성공했습니다.", data));
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    public static <T> ApiResponse<T> error(String code, String message, T data) {
        return new ApiResponse<>(code, message, data);
    }
}
