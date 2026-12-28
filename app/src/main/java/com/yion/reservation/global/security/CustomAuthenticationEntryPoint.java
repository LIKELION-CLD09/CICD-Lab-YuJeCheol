package com.yion.reservation.global.security;

import java.io.IOException;

import org.jspecify.annotations.NonNull;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 미인증 요청 시 401 AUTHENTICATION_REQUIRED 응답 반환
 */
@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final SecurityErrorResponseWriter errorResponseWriter;

    @Override
    public void commence(
           @NonNull HttpServletRequest request,
           @NonNull HttpServletResponse response,
           @NonNull AuthenticationException authException
    ) throws IOException {
        errorResponseWriter.write(response, new SecurityExceptions.AuthenticationRequiredException());
    }
}