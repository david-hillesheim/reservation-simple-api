package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@ExtendWith(MockitoExtension.class)
public class UserControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService service;

    @Captor
    private ArgumentCaptor<UserRequestDto> requestDtoCaptor;

    @Test
    void shouldReturn200ForValidUserCreation() throws Exception{
        String json = """
                {
                    "name" : "Joao",
                    "email" : "joao@email.com"
                }
                """;

        given(service.save(new UserRequestDto("Joao", "joao@email.com")))
                .willReturn(new UserResponseDto(
                        1L,
                        "Joao",
                        "joao@email.com"
                ));

        mvc.perform(
                post("/users")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Joao"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }

    @Test
    void shouldReturn200ForAllUsers() throws Exception{
        List<UserResponseDto> users = List.of(
                new UserResponseDto(
                        1L,
                        "Joao",
                        "joao@email.com"
                ),
                new UserResponseDto(
                        2L,
                        "Maria",
                        "maria@email.com"
                )
        );

        given(service.findAll()).willReturn(users);

        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Joao"));
    }

    @Test
    void shouldReturn200WhenThereAreNoUsers() throws Exception{
        given(service.findAll()).willReturn(List.of());

        mvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturn200ForValidUserId() throws Exception{
        given(service.findById(1L))
                .willReturn(new UserResponseDto(1L, "Joao", "joao@email.com"));

        mvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Joao"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));

        then(service).should().findById(1L);
    }

    @Test
    void shouldReturn404ForNonexistentUser() throws Exception{
        given(service.findById(1L))
                .willThrow(new NotFoundException("Nenhum usuário encontrado para o id: 1"));

        mvc.perform(get("/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhum usuário encontrado para o id: 1"));
    }

    @Test
    void shouldUpdatedUserCorrectly() throws Exception{
        String json = """
                {
                    "name" : "novo nome",
                    "email" : "novoemail@email.com"
                }
                """;

        given(service.update(1L, new UserRequestDto(
                "novo nome",
                "novoemail@email.com"
        ))).willReturn(new UserResponseDto(
                1L,
                "novo nome",
                "novoemail@email.com"
        ));

        mvc.perform(put("/users/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON)
        )
                .andExpect(jsonPath("$.name").value("novo nome"))
                .andExpect(jsonPath("$.email").value("novoemail@email.com"));

        then(service).should().update(eq(1L), requestDtoCaptor.capture());
        UserRequestDto userRequestDto = requestDtoCaptor.getValue();

        assertEquals("novo nome", userRequestDto.name());
        assertEquals("novoemail@email.com", userRequestDto.email());
    }

    @Test
    void shouldReturn404WhenUpdatingNonexistingUser() throws Exception {
        String json = """
                {
                    "name" : "novo nome",
                    "email" : "novoemail@email.com"
                }
                """;

        given(service.update(1L, new UserRequestDto(
                "novo nome",
                "novoemail@email.com"
        ))).willThrow(new NotFoundException("Nenhum usuário encontrado para o id: 1"));

        mvc.perform(put("/users/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhum usuário encontrado para o id: 1"));
    }

    @Test
    void shouldReturn200ForDeletingUserCorrectly()throws Exception {
        mvc.perform(delete("/users/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        then(service).should().deleteById(1L);
    }

    @Test
    void shouldReturn400ForNonNumericId() throws Exception {
        mvc.perform(get("/users/abc"))
                .andExpect(status().isBadRequest());
        then(service).should(never()).findById(any());
    }

}