package com.yion.reservation.api.admin.resources.create;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.admin.resources.create.dto.ResourceCreateInput;
import com.yion.reservation.api.admin.resources.dto.AdminResourceDetailDto;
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
 * 관리자 자원 등록 서비스
 */
@Service
@RequiredArgsConstructor
public class ResourceCreateService {

    private final ResourceRepo resourceRepo;
    private final RoomRepo roomRepo;
    private final EquipmentRepo equipmentRepo;

    /**
     * 자원 유형({@code ROOM} / {@code EQUIPMENT})에 맞는 정합성·중복 검증 후 신규 자원 등록
     */
    @Transactional
    public AdminResourceDetailDto create(ResourceCreateInput input) {
        String name = input.getName().trim();
        String location = input.getLocation().trim();

        if (input.getType() == ResourceType.ROOM) {
            return createRoom(input, name, location);
        }
        return createEquipment(input, name, location);
    }

    /**
     * 회의실 자원 및 상세 정보 생성 (활성 회의실 이름 중복 불가)
     */
    private AdminResourceDetailDto createRoom(ResourceCreateInput input, String name, String location) {
        if (input.getRoom() == null || input.getEquipment() != null) {
            throw new ResourceExceptions.InvalidResourceRequestException("ROOM 유형은 room 정보만 입력해야 합니다.");
        }
        if (resourceRepo.existsByNameAndTypeAndDeletedAtIsNull(name, ResourceType.ROOM)) {
            throw new ResourceExceptions.RoomNameAlreadyExistsException();
        }

        Resource resource = resourceRepo.save(
                Resource.create(name, ResourceType.ROOM, input.getDescription(), location)
        );
        Room room = roomRepo.save(
                Room.create(resource, input.getRoom().getCapacity(), input.getRoom().getAmenities())
        );

        return AdminResourceDetailDto.fromRoom(resource, room);
    }

    /**
     * 공용 장비 자원 및 상세 정보 생성 (관리 번호·시리얼 번호 전체 유일성 검증)
     */
    private AdminResourceDetailDto createEquipment(ResourceCreateInput input, String name, String location) {
        ResourceCreateInput.EquipmentInput eqInput = input.getEquipment();
        if (eqInput == null || input.getRoom() != null) {
            throw new ResourceExceptions.InvalidResourceRequestException("EQUIPMENT 유형은 equipment 정보만 입력해야 합니다.");
        }

        String assetTag = eqInput.getAssetTag().trim();
        if (equipmentRepo.existsByAssetTag(assetTag)) {
            throw new ResourceExceptions.AssetTagAlreadyExistsException();
        }

        String normalizedSerial = Equipment.normalizeSerialNumber(eqInput.getSerialNumber());
        if (normalizedSerial != null && equipmentRepo.existsBySerialNumber(normalizedSerial)) {
            throw new ResourceExceptions.SerialNumberAlreadyExistsException();
        }

        Resource resource = resourceRepo.save(
                Resource.create(name, ResourceType.EQUIPMENT, input.getDescription(), location)
        );
        Equipment equipment = equipmentRepo.save(
                Equipment.create(
                        resource,
                        eqInput.getCategory().trim(),
                        eqInput.getModelName().trim(),
                        assetTag,
                        normalizedSerial
                )
        );

        return AdminResourceDetailDto.fromEquipment(resource, equipment);
    }
}