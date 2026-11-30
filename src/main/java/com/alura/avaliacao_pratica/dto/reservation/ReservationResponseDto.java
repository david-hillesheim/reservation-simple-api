package com.alura.avaliacao_pratica.dto.reservation;

import java.time.LocalDateTime;

public record ReservationResponseDto(
        Long id,
        LocalDateTime beginDate,
        LocalDateTime endDate,
        Integer numberOfPeople
) {}