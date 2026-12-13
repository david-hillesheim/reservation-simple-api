package com.alura.avaliacao_pratica.controller;

import com.alura.avaliacao_pratica.dto.reservation.ReservationRequestDto;
import com.alura.avaliacao_pratica.dto.reservation.ReservationResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.exception.ReservationException;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.enums.ReservationStatus;
import com.alura.avaliacao_pratica.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@WebMvcTest(ReservationController.class)
public class ReservationControllerTests {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ReservationService service;

    @Captor
    private ArgumentCaptor<ReservationRequestDto> requestDtoCaptor;

    private final String requestDtoJson = """
            {
                "beginDate" : "2026-11-30T11:00:00",
                "endDate" : "2026-11-30T13:00:00",
                "roomId" : 1,
                "userId" : 1,
                "numberOfPeople" : 10
            }
            """;

    private final LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 11, 0, 0);

    private final LocalDateTime end = LocalDateTime.of(2026, 11, 30, 13, 0, 0);

    private final ReservationRequestDto requestDto = new ReservationRequestDto(begin, end, 1L, 1L, 10);

    @Test
    void shouldSaveReservation() throws Exception {
        given(service.save(requestDto))
                .willReturn(new ReservationResponseDto(1L, begin, end, 10, ReservationStatus.ACTIVE));

        mvc.perform(post("/reservations")
                .content(requestDtoJson)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.beginDate").value("2026-11-30T11:00:00"))
                .andExpect(jsonPath("$.endDate").value("2026-11-30T13:00:00"))
                .andExpect(jsonPath("$.numberOfPeople").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().save(requestDto);
    }

    @Test
    void shouldReturn400ForInvalidReservationDate() throws Exception {
        given(service.save(requestDto))
                .willThrow(new ReservationException("Datas inválidas!"));

        mvc.perform(post("/reservations")
                .content(requestDtoJson)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.httpStatus").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Datas inválidas!"));

        then(service).should().save(requestDto);
    }

    @Test
    void shouldReturn404ForReservationWithNonexistentUser() throws Exception {
        given(service.save(requestDto))
                .willThrow(new NotFoundException("Nenhum usuário encontrado para o id: 1"));

        mvc.perform(post("/reservations")
                        .content(requestDtoJson)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhum usuário encontrado para o id: 1"));

        then(service).should().save(requestDto);
    }

    @Test
    void shouldReturn400ForInvalidReservationDateFormat() throws Exception {
        String json = """
            {
                "beginDate" : "2026-11-30 - 11:00:00",
                "endDate" : "2026-11-30 - 13:00:00",
                "roomId" : 1,
                "userId" : 1,
                "numberOfPeople" : 10
            }
            """;

        mvc.perform(post("/reservations")
                        .content(json)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(""));

        then(service).shouldHaveNoInteractions();
    }

    @Test
    void shouldReturnReservations() throws Exception {
        List<ReservationResponseDto> reservations = List.of(
                new ReservationResponseDto(1L, begin, end, 10, ReservationStatus.ACTIVE),
                new ReservationResponseDto(2L, begin, end, 15, ReservationStatus.ACTIVE)
        );

        given(service.findAll())
                .willReturn(reservations);

        mvc.perform(get("/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.[0]id").value(1L))
                .andExpect(jsonPath("$.[0]status").value("ACTIVE"))
                .andExpect(jsonPath("$.[1]id").value(2L))
                .andExpect(jsonPath("$.[1]status").value("ACTIVE"));

        then(service).should().findAll();
    }

    @Test
    void shouldReturnReservationById() throws Exception {
        given(service.findById(1L))
                .willReturn(new ReservationResponseDto(1L, begin, end, 10, ReservationStatus.ACTIVE));

        mvc.perform(get("/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.beginDate").value("2026-11-30T11:00:00"))
                .andExpect(jsonPath("$.endDate").value("2026-11-30T13:00:00"))
                .andExpect(jsonPath("$.numberOfPeople").value(10))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        then(service).should().findById(1L);
    }

    @Test
    void shouldReturn404ForNonexistentReservation() throws Exception {
        given(service.findById(1L))
                .willThrow(new NotFoundException("Nenhuma reserva encontrada para o id: 1"));

        mvc.perform(get("/reservations/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma reserva encontrada para o id: 1"));

        then(service).should().findById(1L);
    }

    @Test
    void shouldUpdateReservation() throws Exception {
        LocalDateTime beginReservation = LocalDateTime.of(2026, 11, 30, 12, 0, 0);
        LocalDateTime endReservation = LocalDateTime.of(2026, 11, 30, 14, 0, 0);

        String json = """
            {
                "beginDate" : "2026-11-30T12:00:00",
                "endDate" : "2026-11-30T14:00:00",
                "roomId" : 1,
                "userId" : 1,
                "numberOfPeople" : 15
            }
            """;

        given(service.update(1L, new ReservationRequestDto(beginReservation, endReservation, 1L, 1L, 15)))
                .willReturn(new ReservationResponseDto(1L, beginReservation, endReservation, 15, ReservationStatus.ACTIVE));

        mvc.perform(put("/reservations/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.beginDate").value("2026-11-30T12:00:00"))
                .andExpect(jsonPath("$.endDate").value("2026-11-30T14:00:00"));

        then(service).should().update(eq(1L), requestDtoCaptor.capture());
        ReservationRequestDto dto = requestDtoCaptor.getValue();

        assertEquals(beginReservation, dto.beginDate());
        assertEquals(endReservation, dto.endDate());
    }

    @Test
    void shouldReturn400ForExceededReservationCapacity() throws Exception {
        String json = """
            {
                "beginDate" : "2026-11-30T11:00:00",
                "endDate" : "2026-11-30T13:00:00",
                "roomId" : 1,
                "userId" : 1,
                "numberOfPeople" : 15
            }
            """;

        given(service.update(1L, new ReservationRequestDto(begin, end, 1L, 1L, 15)))
                .willThrow(new ReservationException("Capacidade maior que a disponível para a sala!"));

        mvc.perform(put("/reservations/1")
                .content(json)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.httpStatus").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Capacidade maior que a disponível para a sala!"));

        then(service).should().update(eq(1L), any(ReservationRequestDto.class));
    }

    @Test
    void shouldDeleteReservation() throws Exception {
        mvc.perform(delete("/reservations/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        then(service).should().deleteById(1L);
    }

    @Test
    void shouldCancelReservation() throws Exception {
        given(service.cancelReservation(1L))
                .willReturn(ResponseEntity.ok(new ReservationResponseDto(1L, begin, end, 10, ReservationStatus.CANCELED)));

        mvc.perform(patch("/reservations/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"));

        then(service).should().cancelReservation(1L);
    }

    @Test
    void shouldReturn400WhenReservationIsAlreadyCanceled() throws Exception {
        given(service.cancelReservation(1L))
                .willThrow(new StatusException("Não é possível cancelar uma reserva que já está cancelada!"));

        mvc.perform(patch("/reservations/1/cancel"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.httpStatus").value("400 BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Não é possível cancelar uma reserva que já está cancelada!"));

        then(service).should().cancelReservation(1L);
    }

    @Test
    void shouldReturn404ForCancelingNonexistentReservation() throws Exception {
        given(service.cancelReservation(1L))
                .willThrow(new NotFoundException("Nenhuma reserva encontrada para o id: 1"));

        mvc.perform(patch("/reservations/1/cancel"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.httpStatus").value("404 NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Nenhuma reserva encontrada para o id: 1"));

        then(service).should().cancelReservation(1L);
    }
}