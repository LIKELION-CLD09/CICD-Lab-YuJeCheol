package com.yion.reservation.global.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Swagger 설정 (Authorize, Pageable)
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "로그인 API에서 발급받은 Access Token을 입력하세요."
)
public class SwaggerConfig {

    static {
        SpringDocUtils.getConfig()
                .replaceParameterObjectWithClass(Pageable.class, SwaggerPageable.class);
    }

    @Bean
    public OpenAPI reservationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("사내 회의실·공용 장비 예약 API")
                        .version("v1")
                        .description("""
                                회의실과 공용 장비의 조회, 예약, 승인 및 관리 API입니다.
                                """));
    }

    @Bean
    public GroupedOpenApi authOpenApi() {
        return GroupedOpenApi.builder()
                .group("auth")
                .displayName("인증 API")
                .pathsToMatch("/api/v1/auth/**")
                .build();
    }

    @Bean
    public GroupedOpenApi userOpenApi() {
        return GroupedOpenApi.builder()
                .group("user")
                .displayName("사용자 API")
                .pathsToMatch("/api/v1/resources/**", "/api/v1/reservations/**")
                .build();
    }

    @Bean
    public GroupedOpenApi adminOpenApi() {
        return GroupedOpenApi.builder()
                .group("admin")
                .displayName("관리자 API")
                .pathsToMatch("/api/v1/admin/**")
                .build();
    }

    @Getter
    @Setter
    public static class SwaggerPageable {
        @Schema(description = "페이지 번호 (0부터 시작)", example = "0")
        private Integer page = 0;

        @Schema(description = "한 페이지당 데이터 개수", example = "20")
        private Integer size = 20;

        @Schema(description = "정렬 기준 (예: id,asc)", example = "id,asc")
        private List<String> sort;
    }
}
