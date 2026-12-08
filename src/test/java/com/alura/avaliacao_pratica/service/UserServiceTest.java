package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.model.User;
import com.alura.avaliacao_pratica.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @Test
    void shouldSaveUserCorrectly() {
        given(userRepository.save(any(User.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto response = userService.save(new UserRequestDto(
                "Joao",
                "Joao@email.com"
        ));

        then(userRepository).should().save(userCaptor.capture());
        User user = userCaptor.getValue();

        assertEquals("Joao", user.getName());
        assertEquals("Joao", response.name());
        assertEquals("Joao@email.com", user.getEmail());
        assertEquals("Joao@email.com", response.email());
    }

    @Test
    void shouldThrowExceptionForNonexistentUser() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> userService.findById(1L)
        );

        assertEquals(
                "Nenhum usuário encontrado para o id: 1",
                ex.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionForUpdateWithNonexistentUser() {
        given(userRepository.findById(1L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> userService.update(1L, new UserRequestDto(
                        "Novo Nome",
                        "novoemail@email.com"
                ))
        );

        assertEquals(
                "Nenhum usuário encontrado para o id: 1",
                ex.getMessage()
        );

        then(userRepository).should(never()).save(any(User.class));
    }

    @Test
    void shouldUpdateUserCorrectly() {
        User user = new User(new UserRequestDto(
                "Joao",
                "joao@email.com"
        ));

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(userRepository.save(any(User.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        UserResponseDto response = userService.update(1L, new UserRequestDto(
                "Novo Nome",
                "novoemail@email.com"
        ));

        then(userRepository).should().save(userCaptor.capture());
        User userObject = userCaptor.getValue();

        assertEquals("Novo Nome", response.name());
        assertEquals("Novo Nome", userObject.getName());
        assertEquals("novoemail@email.com", response.email());
        assertEquals("novoemail@email.com", userObject.getEmail());
    }
}