package com.alura.avaliacao_pratica.repository;

import com.alura.avaliacao_pratica.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
