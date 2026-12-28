package com.yion.reservation.global.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.yion.reservation.global.security.auth_user.AuthUserArgumentResolver;

import lombok.RequiredArgsConstructor;

/**
 * Spring MVC 웹 설정 (커스텀 ArgumentResolver 등록)
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthUserArgumentResolver authUserArgumentResolver;

    /**
     * {@link AuthUserArgumentResolver}를 Spring MVC 리졸버 목록에 등록
     */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(authUserArgumentResolver);
    }
}