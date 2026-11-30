package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomResponseDto;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    public RoomResponseDto save(RoomRequestDto requestDto) {
        Room room = repository.save(new Room(requestDto));

        return new RoomResponseDto(
                room.getId(),
                room.getName(),
                room.getCapacity(),
                room.getStatus()
        );
    }

    public List<RoomResponseDto> findAll() {
        return repository.findAll().stream()
                .map(r -> new RoomResponseDto(
                        r.getId(),
                        r.getName(),
                        r.getCapacity(),
                        r.getStatus()
                )).toList();
    }

    public RoomResponseDto findById(Long id) {
        Room room = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma sala encontrada para o id: " + id));

        return new RoomResponseDto(
                room.getId(),
                room.getName(),
                room.getCapacity(),
                room.getStatus()
        );
    }

    public RoomResponseDto update(Long id, RoomRequestDto requestDto) {
        Room updatedRoom = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma sala encontrada para o id: " + id));

        updatedRoom.setCapacity(requestDto.capacity());
        updatedRoom.setName(requestDto.name());
        updatedRoom.setStatus(requestDto.status());

        updatedRoom = repository.save(updatedRoom);

        return new RoomResponseDto(
                updatedRoom.getId(),
                updatedRoom.getName(),
                updatedRoom.getCapacity(),
                updatedRoom.getStatus()
        );
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}