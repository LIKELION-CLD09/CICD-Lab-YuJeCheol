package com.yion.reservation.domain.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 회원 레포지토리
 */
public interface UserRepo extends JpaRepository<User, Long> {

    /**
     * 이메일 중복 여부 확인
     */
    boolean existsByEmail(String email);

    /**
     * 로그인 식별자(이메일)로 회원 단건 조회
     */
    Optional<User> findByEmail(String email);
}