package com.alura.avaliacao_pratica.dto.reservation;

import java.time.LocalDateTime;

public record ReservationRequestDto(
        LocalDateTime beginDate,
        LocalDateTime endDate,
        Long roomId,
        Long userId,
        Integer numberOfPeople
) {}