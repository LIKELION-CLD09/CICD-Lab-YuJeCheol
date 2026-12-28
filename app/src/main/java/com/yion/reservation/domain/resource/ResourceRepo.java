package com.yion.reservation.domain.resource;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


/**
 * 공유 자원 공통 레포지토리
 */
public interface ResourceRepo extends JpaRepository<Resource, Long> {

    /**
     * 활성 자원 중 동일 이름·유형 존재 여부 확인 (활성 회의실 이름 중복 검사용)
     */
    boolean existsByNameAndTypeAndDeletedAtIsNull(String name, ResourceType type);

    /**
     * 자기 자신을 제외한 활성 자원 중 동일 이름·유형 존재 여부 확인 (회의실 정보 수정 시 중복 검사용)
     */
    boolean existsByNameAndTypeAndDeletedAtIsNullAndIdNot(String name, ResourceType type, Long id);

    /**
     * 동시성 제어를 위해 대상 자원에 비관적 쓰기 락({@code PESSIMISTIC_WRITE})을 걸고 단건 조회
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Resource r WHERE r.id = :id")
    Optional<Resource> findByIdForUpdate(@Param("id") Long id);

    /**
     * 조건 필터({@code type}, {@code status}, {@code keyword}, {@code minCapacity}, {@code includeInactive}) 기반 자원 목록 페이징 조회
     */
    @Query("""
            SELECT r
            FROM Resource r
            LEFT JOIN Room rm ON rm.resource = r
            WHERE (:includeInactive = true OR r.deletedAt IS NULL)
              AND (:type IS NULL OR r.type = :type)
              AND (:status IS NULL OR r.status = :status)
              AND (:keyword IS NULL
                   OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(r.location) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:minCapacity IS NULL
                   OR (r.type = com.yion.reservation.domain.resource.ResourceType.ROOM AND rm.capacity >= :minCapacity))
            """)
    Page<Resource> searchResources(
            @Param("includeInactive") boolean includeInactive,
            @Param("type") ResourceType type,
            @Param("status") ResourceStatus status,
            @Param("keyword") String keyword,
            @Param("minCapacity") Integer minCapacity,
            Pageable pageable
    );
}