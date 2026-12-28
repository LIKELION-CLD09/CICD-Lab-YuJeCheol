// global/security/CustomAccessDeniedHandler.java
package com.yion.reservation.global.security;

import java.io.IOException;

import org.jspecify.annotations.NonNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 권한 부족 요청 시 403 ACCESS_DENIED 응답 반환
 */
@Component
@RequiredArgsConstructor
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final SecurityErrorResponseWriter errorResponseWriter;

    @Override
    public void handle(
           @NonNull HttpServletRequest request,
           @NonNull HttpServletResponse response,
           @NonNull AccessDeniedException accessDeniedException
    ) throws IOException {
        errorResponseWriter.write(response, new SecurityExceptions.AccessDeniedException());
    }
}