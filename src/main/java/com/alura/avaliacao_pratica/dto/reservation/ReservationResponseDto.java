package com.alura.avaliacao_pratica.dto.reservation;

import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.model.enums.ReservationStatus;

import java.time.LocalDateTime;

public record ReservationResponseDto(
        Long id,
        LocalDateTime beginDate,
        LocalDateTime endDate,
        Integer numberOfPeople,
        ReservationStatus status
) {
    public ReservationResponseDto(Reservation reservation) {
        this(reservation.getId(), reservation.getBeginDate(), reservation.getEndDate(), reservation.getNumberOfPeople(), reservation.getStatus());
    }
}