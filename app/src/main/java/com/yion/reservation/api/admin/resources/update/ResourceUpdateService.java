package com.yion.reservation.api.admin.resources.update;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.resources.dto.AdminResourceDetailDto;
import com.yion.reservation.api.admin.resources.update.dto.ResourceUpdateInput;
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
 * 관리자 자원 수정 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceUpdateService {

    private final ResourceRepo resourceRepo;
    private final RoomRepo roomRepo;
    private final EquipmentRepo equipmentRepo;

    /**
     * 활성 자원의 공통 정보 및 유형별 상세 정보 수정 (비관적 락 적용)
     */
    @Transactional
    public AdminResourceDetailDto update(Long resourceId, ResourceUpdateInput input) {
        Resource resource = resourceRepo.findByIdForUpdate(resourceId)
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        if (!resource.isActive()) {
            throw new ResourceExceptions.ResourceUnavailableException("비활성화된 자원은 수정할 수 없습니다.");
        }

        String nextName = resolveRequiredText(input.getName(), resource.getName(), "자원 이름은 공백일 수 없습니다.");
        String nextDescription = (input.getDescription() != null) ? input.getDescription() : resource.getDescription();
        String nextLocation = resolveRequiredText(input.getLocation(), resource.getLocation(), "보유 위치는 공백일 수 없습니다.");

        if (resource.getType() == ResourceType.ROOM) {
            return updateRoom(resource, input, nextName, nextDescription, nextLocation);
        }
        return updateEquipment(resource, input, nextName, nextDescription, nextLocation);
    }

    /**
     * 회의실 정보 수정 및 본인 제외 활성 회의실 이름 중복 검증
     */
    private AdminResourceDetailDto updateRoom(
            Resource resource,
            ResourceUpdateInput input,
            String nextName,
            String nextDescription,
            String nextLocation
    ) {
        if (input.getEquipment() != null) {
            throw new ResourceExceptions.InvalidResourceRequestException("ROOM 자원에는 equipment 정보를 수정할 수 없습니다.");
        }

        if (resourceRepo.existsByNameAndTypeAndDeletedAtIsNullAndIdNot(nextName, ResourceType.ROOM, resource.getId())) {
            throw new ResourceExceptions.RoomNameAlreadyExistsException();
        }

        Room room = roomRepo.findById(resource.getId())
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        resource.updateCommon(nextName, nextDescription, nextLocation);

        if (input.getRoom() != null) {
            int nextCapacity = (input.getRoom().getCapacity() != null)
                    ? input.getRoom().getCapacity()
                    : room.getCapacity();
            String nextAmenities = (input.getRoom().getAmenities() != null)
                    ? input.getRoom().getAmenities()
                    : room.getAmenities();
            room.update(nextCapacity, nextAmenities);
        }

        return AdminResourceDetailDto.fromRoom(resource, room);
    }

    /**
     * 공용 장비 정보 수정 및 관리 번호·시리얼 번호 중복 검증 ({@code serialNumber} 빈 문자열은 null 초기화)
     */
    private AdminResourceDetailDto updateEquipment(
            Resource resource,
            ResourceUpdateInput input,
            String nextName,
            String nextDescription,
            String nextLocation
    ) {
        if (input.getRoom() != null) {
            throw new ResourceExceptions.InvalidResourceRequestException("EQUIPMENT 자원에는 room 정보를 수정할 수 없습니다.");
        }

        Equipment equipment = equipmentRepo.findById(resource.getId())
                .orElseThrow(ResourceExceptions.ResourceNotFoundException::new);

        resource.updateCommon(nextName, nextDescription, nextLocation);

        if (input.getEquipment() != null) {
            ResourceUpdateInput.EquipmentUpdateInput eqInput = input.getEquipment();

            String nextCategory = resolveRequiredText(eqInput.getCategory(), equipment.getCategory(), "장비 분류는 공백일 수 없습니다.");
            String nextModelName = resolveRequiredText(eqInput.getModelName(), equipment.getModelName(), "모델명은 공백일 수 없습니다.");
            String nextAssetTag = resolveRequiredText(eqInput.getAssetTag(), equipment.getAssetTag(), "관리 번호는 공백일 수 없습니다.");

            if (equipmentRepo.existsByAssetTagAndResourceIdNot(nextAssetTag, resource.getId())) {
                throw new ResourceExceptions.AssetTagAlreadyExistsException();
            }

            String nextSerial = equipment.getSerialNumber();
            if (eqInput.getSerialNumber() != null) {
                nextSerial = Equipment.normalizeSerialNumber(eqInput.getSerialNumber());
                if (nextSerial != null && equipmentRepo.existsBySerialNumberAndResourceIdNot(nextSerial, resource.getId())) {
                    throw new ResourceExceptions.SerialNumberAlreadyExistsException();
                }
            }

            equipment.update(nextCategory, nextModelName, nextAssetTag, nextSerial);
        }

        return AdminResourceDetailDto.fromEquipment(resource, equipment);
    }

    /**
     * 필수 문자열 필드가 null이면 기존 값을 유지하고, 공백 문자열이면 검증 예외 발생
     */
    private String resolveRequiredText(String candidate, String fallback, String blankMessage) {
        if (candidate == null) {
            return fallback;
        }
        String trimmed = candidate.trim();
        if (trimmed.isEmpty()) {
            throw new ResourceExceptions.InvalidResourceRequestException(blankMessage);
        }
        return trimmed;
    }
}