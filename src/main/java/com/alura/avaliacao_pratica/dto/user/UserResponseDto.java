package com.alura.avaliacao_pratica.dto.user;

public record UserResponseDto(
        Long id,
        String name,
        String email
) {}