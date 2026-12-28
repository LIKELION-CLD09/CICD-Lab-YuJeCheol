package com.yion.reservation.api.resources.detail;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.resources.dto.ResourceDetailDto;
import com.yion.reservation.domain.resource.Equipment;
import com.yion.reservation.domain.resource.EquipmentRepo;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceExceptions;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.domain.resource.Room;
import com.yion.reservation.domain.resource.RoomRepo;

import lombok.RequiredArgsConstructor;

/**
 * 공유 자원 상세 조회 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceDetailService {

    private final ResourceRepo resourceRepo;
    private final RoomRepo roomRepo;
    private final EquipmentRepo equipmentRepo;

    /**
     * 자원 단건 상세 조회 (일반 사용자는 비활성 자원 조회 시 404 반환)
     */
    @Transactional(readOnly = true)
    public ResourceDetailDto getDetail(Long resourceId, boolean isAdmin) {
        Resource resource = resourceRepo.findById(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        if (!resource.isActive() && !isAdmin) {
            throw new ResourceExceptions.ResourceNotFoundException();
        }

        if (resource.getType() == ResourceType.ROOM) {
            Room room = roomRepo.findById(resource.getId())
                    .orElseThrow(() -> new IllegalStateException("ROOM 상세 정보가 누락되었습니다. resourceId=" + resourceId));
            return ResourceDetailDto.fromRoom(resource, room);
        }

        Equipment equipment = equipmentRepo.findById(resource.getId())
                .orElseThrow(() -> new IllegalStateException("EQUIPMENT 상세 정보가 누락되었습니다. resourceId=" + resourceId));
        return ResourceDetailDto.fromEquipment(resource, equipment);
    }
}