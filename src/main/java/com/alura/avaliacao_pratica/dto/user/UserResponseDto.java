package com.alura.avaliacao_pratica.dto.user;

import com.alura.avaliacao_pratica.model.User;

public record UserResponseDto(
        Long id,
        String name,
        String email
) {
    public UserResponseDto(User user) {
        this(user.getId(), user.getName(), user.getEmail());
    }
}