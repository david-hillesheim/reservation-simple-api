package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.ReservationRequestDto;
import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.service.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody ReservationRequestDto requestDto) {
        try{
            return ResponseEntity.ok(service.save(requestDto));
        }catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(Long id) {
        try{

        }catch (RuntimeException ex) {
            // Trabalhar melhor com as excecoes na proxima sessao
        }
    }
}