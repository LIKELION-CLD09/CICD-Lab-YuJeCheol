package com.yion.reservation.global.seed;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.domain.resource.Equipment;
import com.yion.reservation.domain.resource.EquipmentRepo;
import com.yion.reservation.domain.resource.Resource;
import com.yion.reservation.domain.resource.ResourceRepo;
import com.yion.reservation.domain.resource.ResourceType;
import com.yion.reservation.domain.resource.Room;
import com.yion.reservation.domain.resource.RoomRepo;
import com.yion.reservation.domain.user.User;
import com.yion.reservation.domain.user.UserRepo;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 애플리케이션 기동 시 초기 시드 데이터 생성
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SeedDataRunner implements ApplicationRunner {

    private final UserRepo userRepo;
    private final ResourceRepo resourceRepo;
    private final RoomRepo roomRepo;
    private final EquipmentRepo equipmentRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email}")
    private String adminEmail;

    @Value("${app.seed.admin-password}")
    private String adminPassword;

    @Value("${app.seed.user-password}")
    private String userPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedUsers();
        seedRooms();
        seedEquipments();
        log.info("초기 시드 데이터 점검 및 적재 완료");
    }

    private void seedUsers() {
        // 관리자 1명
        if (!userRepo.existsByEmail(adminEmail)) {
            userRepo.save(User.createAdmin(
                    adminEmail,
                    passwordEncoder.encode(adminPassword),
                    "총무 관리자"
            ));
        }

        // 일반 직원 3명
        List<UserSeed> users = List.of(
                new UserSeed("user1@yion.com", "김직원"),
                new UserSeed("user2@yion.com", "이직원"),
                new UserSeed("user3@yion.com", "박직원")
        );

        String encodedUserPw = passwordEncoder.encode(userPassword);
        for (UserSeed seed : users) {
            if (!userRepo.existsByEmail(seed.email())) {
                userRepo.save(User.createUser(seed.email(), encodedUserPw, seed.name()));
            }
        }
    }

    private void seedRooms() {
        if (roomRepo.count() > 0) {
            return;
        }
        List<RoomSeed> rooms = List.of(
                new RoomSeed("회의실 A", "소형 팀 회의실", "3층 301호", 6, "화이트보드, 55인치 모니터"),
                new RoomSeed("회의실 B", "일반 회의실", "3층 302호", 8, "화이트보드, 빔프로젝터"),
                new RoomSeed("회의실 C", "화상 회의실", "4층 401호", 10, "화상회의 카메라, 대형 모니터, 마이크"),
                new RoomSeed("회의실 D", "집중 미팅룸", "4층 402호", 4, "모니터, HDMI 케이블"),
                new RoomSeed("대회의실", "전체 및 고객 미팅용 대회의실", "5층 501호", 20, "듀얼 빔프로젝터, 무선 마이크, 화상회의 시스템"),
                new RoomSeed("세미나룸", "교육 및 워크숍 공간", "5층 502호", 16, "빔프로젝터, 화이트보드 2대")
        );

        for (RoomSeed seed : rooms) {
            Resource resource = resourceRepo.save(
                    Resource.create(seed.name(), ResourceType.ROOM, seed.description(), seed.location())
            );
            roomRepo.save(Room.create(resource, seed.capacity(), seed.amenities()));
        }
    }

    private void seedEquipments() {
        if (equipmentRepo.count() > 0) {
            return;
        }
        List<EquipmentSeed> equipments = List.of(
                new EquipmentSeed("노트북-01", "개발용 공용 노트북", "3층 총무팀 캐비닛", "LAPTOP", "MacBook Pro 14", "EQ-LP-001", "SN-MBP-0001"),
                new EquipmentSeed("노트북-02", "개발용 공용 노트북", "3층 총무팀 캐비닛", "LAPTOP", "MacBook Pro 14", "EQ-LP-002", "SN-MBP-0002"),
                new EquipmentSeed("노트북-03", "업무용 공용 노트북", "3층 총무팀 캐비닛", "LAPTOP", "ThinkPad X1 Carbon", "EQ-LP-003", "SN-TP-0003"),
                new EquipmentSeed("노트북-04", "업무용 공용 노트북", "3층 총무팀 캐비닛", "LAPTOP", "ThinkPad X1 Carbon", "EQ-LP-004", "SN-TP-0004"),
                new EquipmentSeed("프로젝터-01", "이동식 미니 빔프로젝터", "4층 장비 보관함", "PROJECTOR", "LG 시네빔 PF50KA", "EQ-PJ-001", "SN-PJ-0001"),
                new EquipmentSeed("프로젝터-02", "고안시 프레젠테이션 프로젝터", "4층 장비 보관함", "PROJECTOR", "Epson EB-FH06", "EQ-PJ-002", "SN-PJ-0002"),
                new EquipmentSeed("카메라-01", "행사 및 세미나 촬영용 카메라", "5층 미디어실", "CAMERA", "Sony Alpha A7M4", "EQ-CM-001", "SN-CM-0001"),
                new EquipmentSeed("마이크-01", "무선 핀마이크 세트", "5층 미디어실", "AUDIO", "RODE Wireless PRO", "EQ-AU-001", "SN-AU-0001"),
                new EquipmentSeed("태블릿-01", "디자인·회의용 공용 태블릿", "3층 총무팀 캐비닛", "TABLET", "iPad Pro 12.9", "EQ-TB-001", "SN-TB-0001"),
                new EquipmentSeed("태블릿-02", "현장 체크인용 태블릿", "3층 총무팀 캐비닛", "TABLET", "Galaxy Tab S9", "EQ-TB-002", "SN-TB-002")
        );

        for (EquipmentSeed seed : equipments) {
            Resource resource = resourceRepo.save(
                    Resource.create(seed.name(), ResourceType.EQUIPMENT, seed.description(), seed.location())
            );
            equipmentRepo.save(Equipment.create(
                    resource,
                    seed.category(),
                    seed.modelName(),
                    seed.assetTag(),
                    seed.serialNumber()
            ));
        }
    }

    private record UserSeed(String email, String name) {
    }

    private record RoomSeed(String name, String description, String location, int capacity, String amenities) {
    }

    private record EquipmentSeed(
            String name,
            String description,
            String location,
            String category,
            String modelName,
            String assetTag,
            String serialNumber
    ) {
    }
}