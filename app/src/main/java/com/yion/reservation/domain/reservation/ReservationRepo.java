package com.yion.reservation.domain.reservation;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 예약 레포지토리
 */
public interface ReservationRepo extends JpaRepository<Reservation, Long> {

    /**
     * 특정 시각 기준 현재 이용 중({@code APPROVED} &amp;&amp; {@code startAt <= now < endAt})인 예약 존재 여부 확인
     */
    boolean existsByResource_IdAndStatusAndStartAtLessThanEqualAndEndAtGreaterThan(
            Long resourceId,
            ReservationStatus status,
            LocalDateTime startBoundary,
            LocalDateTime endBoundary
    );

    /**
     * 특정 시각 이후 시작 예정({@code startAt > now})인 유효 예약 목록 조회
     */
    List<Reservation> findAllByResource_IdAndStatusInAndStartAtAfter(
            Long resourceId,
            Collection<ReservationStatus> statuses,
            LocalDateTime now
    );

    /**
     * 동일 자원의 유효 예약과 반개구간 {@code [startAt, endAt)} 시간이 1초라도 겹치는지 확인
     */
    boolean existsByResource_IdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
            Long resourceId,
            Collection<ReservationStatus> statuses,
            LocalDateTime newEndAt,
            LocalDateTime newStartAt
    );

    /**
     * 특정 예약을 제외한 동일 자원의 유효 예약과 시간이 겹치는지 확인 (관리자 승인 시 재검증용)
     */
    boolean existsByResource_IdAndIdNotAndStatusInAndStartAtLessThanAndEndAtGreaterThan(
            Long resourceId,
            Long excludeReservationId,
            Collection<ReservationStatus> statuses,
            LocalDateTime newEndAt,
            LocalDateTime newStartAt
    );

    /**
     * 자원 락 선획득을 위해 예약 ID에 연결된 자원 ID만 스칼라 조회 (영속성 컨텍스트 캐싱 방지)
     */
    @Query("SELECT r.resource.id FROM Reservation r WHERE r.id = :reservationId")
    Optional<Long> findResourceIdById(@Param("reservationId") Long reservationId);

    /**
     * 예약자({@code user})와 공유 자원({@code resource})을 함께 페치 조인하여 예약 단건 조회
     */
    @Query("SELECT r FROM Reservation r JOIN FETCH r.user JOIN FETCH r.resource WHERE r.id = :reservationId")
    Optional<Reservation> findByIdWithUserAndResource(@Param("reservationId") Long reservationId);

    /**
     * 조건 필터({@code userId}, {@code resourceId}, {@code status}, {@code from}, {@code to}) 기반 예약 목록 페이징 조회
     */
    @Query(
            value = """
                    SELECT r
                    FROM Reservation r
                    JOIN FETCH r.user
                    JOIN FETCH r.resource
                    WHERE (:userId IS NULL OR r.user.id = :userId)
                      AND (:resourceId IS NULL OR r.resource.id = :resourceId)
                      AND (:status IS NULL OR r.status = :status)
                      AND (:from IS NULL OR r.startAt >= :from)
                      AND (:to IS NULL OR r.startAt <= :to)
                    """,
            countQuery = """
                    SELECT COUNT(r)
                    FROM Reservation r
                    WHERE (:userId IS NULL OR r.user.id = :userId)
                      AND (:resourceId IS NULL OR r.resource.id = :resourceId)
                      AND (:status IS NULL OR r.status = :status)
                      AND (:from IS NULL OR r.startAt >= :from)
                      AND (:to IS NULL OR r.startAt <= :to)
                    """
    )
    Page<Reservation> searchReservations(
            @Param("userId") Long userId,
            @Param("resourceId") Long resourceId,
            @Param("status") ReservationStatus status,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable
    );
}