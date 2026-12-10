package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomResponseDto;
import com.alura.avaliacao_pratica.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<RoomResponseDto> save(@RequestBody RoomRequestDto requestDto) {
        return ResponseEntity.ok(service.save(requestDto));
    }

    @GetMapping
    public ResponseEntity<List<RoomResponseDto>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponseDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RoomResponseDto> update(@PathVariable Long id, @RequestBody RoomRequestDto requestDto) {
        return ResponseEntity.ok(service.update(id, requestDto));
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        service.deleteById(id);
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<RoomResponseDto> deactivateRoom(@PathVariable Long id) {
        return ResponseEntity.ok(service.deactivateRoom(id));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<RoomResponseDto> activateRoom(@PathVariable Long id) {
        return ResponseEntity.ok(service.activateRoom(id));
    }
}