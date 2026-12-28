package com.yion.reservation.global.security.paths;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;

/**
 * 인증 없이 접근 가능한 Public 엔드포인트 목록
 */
public class SecurityPaths {

    public static final List<PublicEndpoint> PUBLIC_ENDPOINTS = List.of(
            new PublicEndpoint(null, "/error"),
            // [실습 전용] MinIO S3 연동 테스트용 엔드포인트 (운영 적용 시 제거 또는 인증 필요)
            new PublicEndpoint(null, "/api/files"),
            new PublicEndpoint(null, "/api/files/**"),
            //
            new PublicEndpoint(HttpMethod.GET, "/actuator/health"),
            new PublicEndpoint(HttpMethod.GET, "/actuator/health/**"),
            new PublicEndpoint(HttpMethod.GET, "/api/version"),
            new PublicEndpoint(HttpMethod.GET, "/swagger-ui.html"),
            new PublicEndpoint(HttpMethod.GET, "/swagger-ui/**"),
            new PublicEndpoint(HttpMethod.GET, "/v3/api-docs/**"),
            new PublicEndpoint(HttpMethod.POST, "/api/v1/auth/signup"),
            new PublicEndpoint(HttpMethod.POST, "/api/v1/auth/login"),
            new PublicEndpoint(HttpMethod.POST, "/api/v1/auth/refresh-token")
    );

    @Getter
    public static class PublicEndpoint {
        private final HttpMethod method;
        private final String pattern;
        private final RequestMatcher matcher;

        public PublicEndpoint(HttpMethod method, String pattern) {
            this.method = method;
            this.pattern = pattern;
            this.matcher = (method == null)
                    ? PathPatternRequestMatcher.withDefaults().matcher(pattern)
                    : PathPatternRequestMatcher.withDefaults().matcher(method, pattern);
        }

        public boolean matches(HttpServletRequest request) {
            return matcher.matches(request);
        }
    }
}