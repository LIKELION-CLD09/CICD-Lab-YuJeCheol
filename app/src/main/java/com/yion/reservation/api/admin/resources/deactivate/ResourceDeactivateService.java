package com.yion.reservation.api.admin.resources.deactivate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.resources.deactivate.dto.ResourceDeactivateInput;
import com.yion.reservation.api.admin.resources.support.ResourceReservationConflictGuard;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 비활성화(소프트 삭제) 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceDeactivateService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final ResourceRepo resourceRepo;
    private final ResourceReservationConflictGuard conflictGuard;

    /**
     * 비관적 락 획득 후 이용 중/예정 예약 검증을 거쳐 자원 소프트 삭제({@code deletedAt} 기록)
     */
    @Transactional
    public LocalDateTime deactivate(Long resourceId, ResourceDeactivateInput input) {
        Resource resource = resourceRepo.findByIdForUpdate(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        if (!resource.isActive()) {
            throw new ResourceExceptions.ResourceUnavailableException("이미 비활성화된 자원입니다.");
        }

        boolean force = input != null && input.isForce();
        String reason = (input != null) ? input.getReason() : null;

        LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
        conflictGuard.handleExistingReservations(resourceId, now, force, reason);

        resource.softDelete(now);
        return resource.getDeletedAt();
    }
}