package com.yion.reservation.global.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.yion.reservation.global.exception.BaseException;
import com.yion.reservation.global.http.ApiResponse;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

/**
 * Security 필터 계층에서 공통 {@link ApiResponse} 에러 응답을 작성하는 헬퍼
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public void write(HttpServletResponse response, BaseException exception) throws IOException {
        response.setStatus(exception.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String body = objectMapper.writeValueAsString(
                ApiResponse.error(exception.getCode(), exception.getMessage())
        );
        response.getWriter().write(body);
    }
}