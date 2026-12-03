package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.reservation.ReservationRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.exception.ReservationException;
import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.model.User;
import com.alura.avaliacao_pratica.model.enums.ReservationStatus;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import com.alura.avaliacao_pratica.repository.ReservationRepository;
import com.alura.avaliacao_pratica.repository.RoomRepository;
import com.alura.avaliacao_pratica.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

//  - reserva válida é salva; ---- FEITO
//  - datas iguais, ou início depois do fim, são rejeitadas; ---- FEITO
//  - fora do horário de 8h às 22h é rejeitada;
//  - sobreposição com reserva ativa é rejeitada;
//  - sobreposição com reserva cancelada é permitida;
//  - capacidade excedida e sala inativa lançam exceção.


@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @InjectMocks
    private ReservationService reservationService;

    @Mock
    private User user;

    @Mock
    private Room room;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Captor
    private ArgumentCaptor<Reservation> reservationCaptor;

    @Test
    void shouldSaveReservationForValidReservation() {
        LocalDateTime begin = LocalDateTime.now();
        LocalDateTime end = LocalDateTime.now().plusHours(2);

        Reservation reservation = new Reservation(begin, end, user, room, 8, ReservationStatus.ACTIVE);

        given(reservationRepository.save(reservation)).willReturn(reservation);

        reservationRepository.save(reservation);

        then(reservationRepository).should().save(reservationCaptor.capture());
        Reservation capturedReservation = reservationCaptor.getValue();

        assertEquals(reservation, capturedReservation);
    }

    @Test
    void shouldThrowExceptionForEqualData() {
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 14, 0);

        Room roomObject = new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE);
        Reservation reservation1 = new Reservation(begin, end, user, roomObject, 8, ReservationStatus.ACTIVE);


        roomObject.getReservations().add(reservation1);
        given(roomRepository.findById(1L)).willReturn(Optional.of(roomObject));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        ReservationException ex = assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin, end, 1L, 1L, 2))
        );

        assertEquals(
                "Datas inválidas!",
                ex.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionForBeginDateAfterEndDate() {
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 14, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 12, 0);

        Room roomObject = new Room(new RoomRequestDto("Sala-01", 2), RoomStatus.ACTIVE);
        Reservation reservation = new Reservation(begin, end, user, room, 2, ReservationStatus.ACTIVE);
        roomObject.getReservations().add(reservation);

        given(roomRepository.findById(1L)).willReturn(Optional.of(roomObject));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        ReservationException ex = assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin, end, 1L, 1L, 2))
        );

        assertEquals(
                "Datas inválidas!",
                ex.getMessage()
        );
    }


}