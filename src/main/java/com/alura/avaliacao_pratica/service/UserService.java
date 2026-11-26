package com.alura.avaliacao_pratica.service;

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

    public User save(User user) {
        return repository.save(user);
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public User findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhum usuário encontrado para o id: " + id));
    }

    public User update(Long id, User user) {
        User updatedUser = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nenhum usuário encontrado para o id: " + id));

        updatedUser.setName(user.getName());
        updatedUser.setReservations(user.getReservations());
        updatedUser.setEmail(user.getEmail());

        return repository.save(updatedUser);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}