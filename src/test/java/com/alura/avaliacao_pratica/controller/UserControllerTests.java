package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserResponseDto;
import com.alura.avaliacao_pratica.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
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
    void shouldReturn200ForValidUserId() throws Exception{
        given(service.findById(1L))
                .willReturn(new UserResponseDto(1L, "Joao", "joao@email.com"));

        mvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Joao"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }
}

//| # | Teste | O que verificar |
//|---|---|---|
//| 1 | `POST /users` | Envia `{"name": ..., "email": ...}`. Status 200, `$.id`, `$.name` e `$.email` do DTO simulado. Com captor, o `UserRequestDto` passado ao `save` tem os valores enviados. |
//| 2 | `GET /users` | Status 200, `$.length()` igual ao tamanho da lista simulada e `$[0].name` correto. |
//| 3 | `GET /users` sem usuários | Status 200 e `[]`. |
//| 4 | `GET /users/{id}` existente | Status 200 e campos do DTO. `verify(service).findById(1L)`. |
//| 5 | `GET /users/{id}` inexistente | Service lança `NotFoundException`. Status 404, `$.httpStatus == "NOT_FOUND"` e `$.messsage` com a mensagem. |
//| 6 | `PUT /users/{id}` | Status 200 e dados novos no JSON. `verify(service).update(eq(1L), any())` e captor com os valores enviados. |
//| 7 | `PUT /users/{id}` inexistente | Status 404. |
//| 8 | `DELETE /users/{id}` | Status 200, corpo vazio e `verify(service).deleteById(1L)`. |
//| 9 | Id não numérico | `GET /users/abc` dá 400 e `verifyNoInteractions(service)`. |