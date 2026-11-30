package com.alura.avaliacao_pratica.dto.room;

import com.alura.avaliacao_pratica.model.enums.RoomStatus;

public record RoomResponseDto(
        Long id,
        String name,
        Integer capacity,
        RoomStatus status
) {}