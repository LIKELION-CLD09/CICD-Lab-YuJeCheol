package com.yion.reservation.domain.user;

import com.yion.reservation.domain.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    private User(String email, String passwordHash, String name, UserRole role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.role = role;
    }

    /**
     * 일반 직원({@code USER}) 계정 생성
     * @param email        로그인 식별용 이메일
     * @param passwordHash 단방향 해시 처리된 비밀번호
     * @param name         사용자 이름
     * @return 생성된 일반 사용자 엔티티
     */
    public static User createUser(String email, String passwordHash, String name) {
        return new User(email, passwordHash, name, UserRole.USER);
    }

    /**
     * 관리자({@code ADMIN}) 계정 생성 (초기 시드 적재 등 내부 관리 전용)
     * @param email        로그인 식별용 이메일
     * @param passwordHash 단방향 해시 처리된 비밀번호
     * @param name         관리자 이름
     * @return 생성된 관리자 엔티티
     */
    public static User createAdmin(String email, String passwordHash, String name) {
        return new User(email, passwordHash, name, UserRole.ADMIN);
    }


    /**
     * 관리자 권한 여부 확인
     *
     * @return boolean
     */
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }
}