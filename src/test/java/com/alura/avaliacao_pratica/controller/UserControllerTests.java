package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@WebMvcTest(UserController.class)
public class UserControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserService service;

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
    void shouldReturnAllUsers() throws Exception{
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
    void shouldReturnEmptyListWhenThereAreNoUsers() throws Exception{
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
    void shouldThrowExceptionForNonexistentUser() throws Exception{
        given(service.findById(1L))
                .willThrow(NotFoundException.class);

        mvc.perform(get("/users/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhum usuário encontrado para o id: 1"));
    }

}

//| # | Teste | O que verificar |
//|---|---|---|
//| 4 | `GET /users/{id}` existente | Status 200 e campos do DTO. `verify(service).findById(1L)`. |
//| 5 | `GET /users/{id}` inexistente | Service lança `NotFoundException`. Status 404, `$.httpStatus == "NOT_FOUND"` e `$.messsage` com a mensagem. |
//| 6 | `PUT /users/{id}` | Status 200 e dados novos no JSON. `verify(service).update(eq(1L), any())` e captor com os valores enviados. |
//| 7 | `PUT /users/{id}` inexistente | Status 404. |
//| 8 | `DELETE /users/{id}` | Status 200, corpo vazio e `verify(service).deleteById(1L)`. |
//| 9 | Id não numérico | `GET /users/abc` dá 400 e `verifyNoInteractions(service)`. |