package com.yion.reservation.domain.resource;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 회의실 레포지토리
 */
public interface RoomRepo extends JpaRepository<Room, Long> {
}