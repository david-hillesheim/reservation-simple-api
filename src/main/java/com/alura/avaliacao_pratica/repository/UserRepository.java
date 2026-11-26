package com.alura.avaliacao_pratica.repository;

import com.alura.avaliacao_pratica.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
