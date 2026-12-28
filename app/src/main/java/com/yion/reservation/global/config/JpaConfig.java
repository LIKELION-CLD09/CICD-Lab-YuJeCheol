package com.yion.reservation.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * JPA Auditing(생성일, 수정일 자동 관리) 기능을 활성화하는 설정 클래스
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
