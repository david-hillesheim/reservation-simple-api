package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import com.alura.avaliacao_pratica.repository.RoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public RoomResponseDto save(RoomRequestDto requestDto) {
        Room room = repository.save(new Room(requestDto, RoomStatus.ATIVA));

        return new RoomResponseDto(room);
    }

    public List<RoomResponseDto> findAll() {
        return repository.findAll().stream()
                .map(RoomResponseDto::new).toList();
    }

    public RoomResponseDto findById(Long id) {
        Room room = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + id));

        return new RoomResponseDto(room);
    }

    public RoomResponseDto update(Long id, RoomRequestDto requestDto) {
        Room updatedRoom = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + id));

        updatedRoom.setCapacity(requestDto.capacity());
        updatedRoom.setName(requestDto.name());
        updatedRoom.setStatus(requestDto.status());

        updatedRoom = repository.save(updatedRoom);

        return new RoomResponseDto(updatedRoom);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public ResponseEntity<RoomResponseDto> deactivateRoom(Long id) {
        Room room = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + id));

        room.deactivateRoom();

        repository.save(room);

        return ResponseEntity.ok().body(new RoomResponseDto(room));
    }

    public ResponseEntity<RoomResponseDto> activateRoom(Long id) {
        Room room = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + id));

        room.activateRoom();

        repository.save(room);

        return ResponseEntity.ok().body(new RoomResponseDto(room));
    }
}