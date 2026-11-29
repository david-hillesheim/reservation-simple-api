package com.alura.avaliacao_pratica.dto;

import java.time.LocalDateTime;

public record ReservationResponseDto(
        LocalDateTime beginDate,
        LocalDateTime endDate,
        Integer numberOfPeople
) {}