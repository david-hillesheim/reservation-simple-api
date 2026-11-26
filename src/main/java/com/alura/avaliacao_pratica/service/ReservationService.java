package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.repository.ReservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public Reservation save(Reservation reservation) {
        return repository.save(reservation);
    }

    public List<Reservation> findAll() {
        return repository.findAll();
    }

    public Reservation findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma reserva encontrada para o id: " + id));
    }

    public Reservation update(Long id, Reservation reservation) {
        Reservation updatedReservation = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhuma reserva encontrada para o id: " + id));

        updatedReservation.setBeginDate(reservation.getBeginDate());
        updatedReservation.setEndDate(reservation.getEndDate());
        updatedReservation.setRoom(reservation.getRoom());
        updatedReservation.setUser(reservation.getUser());

        return repository.save(updatedReservation);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}