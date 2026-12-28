package com.yion.reservation.domain.resource;

import org.springframework.http.HttpStatus;

import com.yion.reservation.global.exception.BaseException;

/**
 * 공유 자원 관련 도메인 예외
 */
public class ResourceExceptions {

    /**
     * 요청한 자원이 존재하지 않거나 일반 사용자가 비활성 자원에 접근한 경우 (404)
     */
    public static class ResourceNotFoundException extends BaseException {
        public ResourceNotFoundException() {
            super("RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND, "자원을 찾을 수 없습니다.");
        }
    }

    /**
     * 자원 상태·비활성화·진행 중/예정 예약 충돌로 처리할 수 없는 경우 (409)
     */
    public static class ResourceUnavailableException extends BaseException {
        public ResourceUnavailableException(String message) {
            super("RESOURCE_UNAVAILABLE", HttpStatus.CONFLICT, message);
        }
    }

    /**
     * 활성 회의실 이름이 중복된 경우 (409)
     */
    public static class RoomNameAlreadyExistsException extends BaseException {
        public RoomNameAlreadyExistsException() {
            super("ROOM_NAME_ALREADY_EXISTS", HttpStatus.CONFLICT, "이미 사용 중인 회의실 이름입니다.");
        }
    }

    /**
     * 공용 장비 관리 번호({@code asset_tag})가 중복된 경우 (409)
     */
    public static class AssetTagAlreadyExistsException extends BaseException {
        public AssetTagAlreadyExistsException() {
            super("EQUIPMENT_ASSET_TAG_ALREADY_EXISTS", HttpStatus.CONFLICT, "이미 등록된 장비 관리 번호입니다.");
        }
    }

    /**
     * 공용 장비 시리얼 번호({@code serial_number})가 중복된 경우 (409)
     */
    public static class SerialNumberAlreadyExistsException extends BaseException {
        public SerialNumberAlreadyExistsException() {
            super("EQUIPMENT_SERIAL_NUMBER_ALREADY_EXISTS", HttpStatus.CONFLICT, "이미 등록된 장비 시리얼 번호입니다.");
        }
    }

    /**
     * 자원 유형과 상세 정보 불일치, 사유 누락 등 요청 값이 잘못된 경우 (400)
     */
    public static class InvalidResourceRequestException extends BaseException {
        public InvalidResourceRequestException(String message) {
            super("VALIDATION_ERROR", HttpStatus.BAD_REQUEST, message);
        }
    }
}