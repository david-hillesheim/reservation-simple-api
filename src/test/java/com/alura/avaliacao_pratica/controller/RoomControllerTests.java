package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import com.alura.avaliacao_pratica.service.RoomService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(RoomController.class)
public class RoomControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RoomService service;

    @Captor
    private ArgumentCaptor<RoomRequestDto> requestDtoCaptor;

    @Test
    void shouldReturn200ForCorrectRoomCreation() throws Exception {
        String json = """
                {
                    "name" : "Sala-01",
                    "capacity" : 20
                }
                """;
        given(service.save(new RoomRequestDto("Sala-01", 20))).willReturn(new RoomResponseDto(
                1L,
                "Sala-01",
                20,
                RoomStatus.ACTIVE
        ));

        mvc.perform(post("/rooms")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.name").value("Sala-01"))
                .andExpect(jsonPath("$.capacity").value("20"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().save(requestDtoCaptor.capture());
        RoomRequestDto requestDto = requestDtoCaptor.getValue();

        assertEquals("Sala-01", requestDto.name());
        assertEquals(20, requestDto.capacity());
    }

    @Test
    void shouldReturnAllRooms() throws Exception {
        given(service.findAll()).willReturn(List.of(
                new RoomResponseDto(1L, "Sala1", 1, RoomStatus.ACTIVE),
                new RoomResponseDto(2L, "Sala2", 2, RoomStatus.INACTIVE)
        ));

        mvc.perform(get("/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Sala1"))
                .andExpect(jsonPath("$[0].capacity").value(1))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Sala2"))
                .andExpect(jsonPath("$[1].capacity").value(2))
                .andExpect(jsonPath("$[1].status").value("INACTIVE"));
    }

    @Test
    void shouldReturnRoomById() throws Exception {
        given(service.findById(1L))
                .willReturn(new RoomResponseDto(1L, "Sala-01", 10, RoomStatus.ACTIVE));
        mvc.perform(get("/rooms/1"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Sala-01"))
                .andExpect(jsonPath("$.capacity").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().findById(1L);
    }

    @Test
    void shouldReturn404ForNonexistentRoom() throws Exception {
        given(service.findById(1L))
                .willThrow(new NotFoundException("Nenhuma sala encontrada para o id: 1"));

        mvc.perform(get("/rooms/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma sala encontrada para o id: 1"));
    }

    @Test
    void shouldUpdateRoomWithNewData() throws Exception {
        String json = """
                {
                    "name" : "Nova sala",
                    "capacity" : 10
                }
                """;

        given(service.update(1L, new RoomRequestDto(
                "Nova sala",
                10
        ))).willReturn(new RoomResponseDto(
                1L,
                "Nova sala",
                10,
                RoomStatus.ACTIVE
        ));

        mvc.perform(put("/rooms/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nova sala"))
                .andExpect(jsonPath("$.capacity").value(10));

        then(service).should().update(1L, new RoomRequestDto("Nova sala", 10));
    }

    @Test
    void shouldReturn404ForUpdatingNonexistentRoom() throws Exception {
        String json = """
                {
                    "name" : "nome",
                    "capacity" : 10
                }
                """;

        given(service.update(1L, new RoomRequestDto("nome", 10)))
                .willThrow(new NotFoundException("Nenhuma sala encontrada para o id: 1"));
        mvc.perform(put("/rooms/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma sala encontrada para o id: 1"));
    }

    @Test
    void shouldDeleteRoom() throws Exception {
        mvc.perform(delete("/rooms/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        then(service).should().deleteById(1L);
    }

    @Test
    void shouldDeactivateRoom() throws Exception {
        given(service.deactivateRoom(1L)).willReturn(new RoomResponseDto(1L, "Sala", 1, RoomStatus.INACTIVE));

        mvc.perform(patch("/rooms/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        then(service).should().deactivateRoom(1L);
    }

    @Test
    void shouldReturn400WhenRoomIsAlreadyInactive() throws Exception {
        given(service.deactivateRoom(1L))
                .willThrow(new StatusException("Não é possível desativar uma sala que já está desativada!"));

        mvc.perform(patch("/rooms/1/deactivate"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.httpStatus").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Não é possível desativar uma sala que já está desativada!"));

        then(service).should().deactivateRoom(1L);
    }

    @Test
    void shouldActivateRoom() throws Exception {
        given(service.activateRoom(1L))
                .willReturn(new RoomResponseDto(1L, "Sala", 10, RoomStatus.ACTIVE));

        mvc.perform(patch("/rooms/1/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().activateRoom(1L);
    }

    @Test
    void shouldReturn400WhenRoomIsAlreadyActive() throws Exception {
        given(service.activateRoom(1L))
                .willThrow(new StatusException("Não é possível ativar uma sala que já está ativada!"));

        mvc.perform(patch("/rooms/1/activate"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.httpStatus").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Não é possível ativar uma sala que já está ativada!"));
    }

    @Test
    void shouldReturn404ForActivatingNonexistentRoom() throws Exception {
        given(service.activateRoom(1L))
                .willThrow(new NotFoundException("Nenhuma sala encontrada para o id: 1"));

        mvc.perform(patch("/rooms/1/activate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma sala encontrada para o id: 1"));

        then(service).should().activateRoom(1L);
    }

    @Test
    void shouldReturn404ForDeactivatingNonexistentRoom() throws Exception {
        given(service.deactivateRoom(1L))
                .willThrow(new NotFoundException("Nenhuma sala encontrada para o id: 1"));

        mvc.perform(patch("/rooms/1/deactivate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma sala encontrada para o id: 1"));

        then(service).should().deactivateRoom(1L);
    }
}