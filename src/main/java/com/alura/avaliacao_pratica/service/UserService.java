package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.model.User;
import com.alura.avaliacao_pratica.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public UserResponseDto save(UserRequestDto requestDto) {
         User user = repository.save(new User(requestDto));

         return new UserResponseDto(user);
    }

    public List<UserResponseDto> findAll() {
        return repository.findAll().stream()
                .map(UserResponseDto::new).toList();
    }

    public UserResponseDto findById(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhum usuário encontrado para o id: " + id));

        return new UserResponseDto(user);
    }

    public UserResponseDto update(Long id, UserRequestDto requestDto) {
        User updatedUser = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhum usuário encontrado para o id: " + id));

        updatedUser.setName(requestDto.name());
        updatedUser.setEmail(requestDto.email());

        updatedUser = repository.save(updatedUser);

        return new UserResponseDto(updatedUser);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}