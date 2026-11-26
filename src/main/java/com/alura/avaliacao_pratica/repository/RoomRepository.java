package com.alura.avaliacao_pratica.repository;

import com.alura.avaliacao_pratica.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}
