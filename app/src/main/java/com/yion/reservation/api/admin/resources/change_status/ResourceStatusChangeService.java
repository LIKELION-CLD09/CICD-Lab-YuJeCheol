package com.yion.reservation.api.admin.resources.change_status;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.resources.change_status.dto.ResourceStatusChangeInput;
import com.yion.reservation.api.admin.resources.support.ResourceReservationConflictGuard;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.domain.resource.ResourceStatus;

import lombok.RequiredArgsConstructor;

/**
 * 관리자 자원 상태 변경 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceStatusChangeService {

    private static final ZoneId SEOUL_ZONE = ZoneId.of("Asia/Seoul");

    private final ResourceRepo resourceRepo;
    private final ResourceReservationConflictGuard conflictGuard;

    /**
     * 자원 상태 변경 ({@code MAINTENANCE}/{@code UNAVAILABLE} 전환 시 비관적 락 및 예약 충돌 검증 수행)
     */
    @Transactional
    public ResourceStatus changeStatus(Long resourceId, ResourceStatusChangeInput input) {
        Resource resource = resourceRepo.findByIdForUpdate(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        if (!resource.isActive()) {
            throw new ResourceExceptions.ResourceUnavailableException("비활성화된 자원의 상태는 변경할 수 없습니다.");
        }

        if (input.getStatus() != ResourceStatus.AVAILABLE) {
            LocalDateTime now = LocalDateTime.now(SEOUL_ZONE).truncatedTo(ChronoUnit.SECONDS);
            conflictGuard.handleExistingReservations(resourceId, now, input.isForce(), input.getReason());
        }

        resource.changeStatus(input.getStatus());
        return resource.getStatus();
    }
}