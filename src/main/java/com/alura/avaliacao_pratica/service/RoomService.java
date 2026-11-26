package com.alura.avaliacao_pratica.service;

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

    public Room save(Room room) {
        return repository.save(room);
    }

    public List<Room> findAll() {
        return repository.findAll();
    }

    public Room findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma sala encontrada para o id: " + id));
    }

    public Room update(Long id, Room room) {
        Room updatedRoom = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma sala encontrada para o id: " + id));

        updatedRoom.setCapacity(room.getCapacity());
        updatedRoom.setName(room.getName());
        updatedRoom.setReservations(room.getReservations());
        updatedRoom.setStatus(room.getStatus());

        return repository.save(updatedRoom);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}