package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.reservation.ReservationRequestDto;
import com.alura.avaliacao_pratica.dto.reservation.ReservationResponseDto;
import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.user.UserRequestDto;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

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
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 14, 0);

        ReservationRequestDto reservationRequestDto = new ReservationRequestDto(begin, end, 1L, 1L, 10);
        Room roomObject = new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE);

        given(reservationRepository.save(any(Reservation.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
        given(roomRepository.findById(1L)).willReturn(Optional.of(roomObject));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        reservationService.save(reservationRequestDto);

        then(reservationRepository).should().save(reservationCaptor.capture());
        Reservation saved = reservationCaptor.getValue();

        assertEquals(begin, saved.getBeginDate());
        assertEquals(end, saved.getEndDate());
        assertEquals(ReservationStatus.ACTIVE, saved.getStatus());
        assertEquals(10, saved.getNumberOfPeople());
        assertSame(user, saved.getUser());
        assertSame(roomObject, saved.getRoom());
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

    // Testa se qualquer horário que comece ou termine no intervalo das 22h - 8h é lançado a exceção
    @Test
    void shouldThrowExceptionForInvalidDateInterval() {
        LocalDateTime begin1 = LocalDateTime.of(2026, 12, 4, 21, 0);
        LocalDateTime begin2 = LocalDateTime.of(2026, 12, 4, 21, 0);
        LocalDateTime begin3 = LocalDateTime.of(2026, 12, 5, 7, 59);

        LocalDateTime end1 = LocalDateTime.of(2026, 12, 4, 23, 0);
        LocalDateTime end2 = LocalDateTime.of(2026, 12, 5, 22, 1);
        LocalDateTime end3 = LocalDateTime.of(2026, 12, 5, 9, 0);

        given(roomRepository.findById(1L)).willReturn(Optional.of(room));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin1, end1, 1L, 1L, 2))
        );

        assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin2, end2, 1L, 1L, 2))
        );

        assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin3, end3, 1L, 1L, 2))
        );
    }

    @Test
    void shouldAllowOverlapForCanceledReservation() {
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 14, 0);

        Room roomObject = new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE);
        Reservation reservation1 = new Reservation(begin, end, user, roomObject, 8, ReservationStatus.CANCELED);
        roomObject.getReservations().add(reservation1);

        given(roomRepository.findById(1L)).willReturn(Optional.of(roomObject));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(reservationRepository.save(any(Reservation.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(
                () -> reservationService.save(new ReservationRequestDto(begin, end, 1L, 1L, 8))
        );
    }

    @Test
    void shouldThrowExceptionForExceededCapacity() {
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 14, 0);

        Room activedRoom = new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE);

        given(roomRepository.findById(1L)).willReturn(Optional.of(activedRoom));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        ReservationException ex = assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin, end, 1L, 1L, 11))
        );

        assertEquals(
                "Capacidade maior que a disponível para a sala!",
                ex.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionForInactiveRoom() {
        LocalDateTime begin = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime end = LocalDateTime.of(2026, 11, 30, 14, 0);

        Room inactivedRoom = new Room(new RoomRequestDto("Sala-02", 12), RoomStatus.INACTIVE);

        given(roomRepository.findById(1L)).willReturn(Optional.of(inactivedRoom));
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        ReservationException ex = assertThrows(
                ReservationException.class,
                () -> reservationService.save(new ReservationRequestDto(begin, end, 1L, 1L, 11))
        );

        assertEquals(
                "A sala está inativa no momento!",
                ex.getMessage()
        );
    }
}