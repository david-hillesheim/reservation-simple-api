package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.dto.reservation.ReservationRequestDto;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.enums.ReservationStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class ReservationTest {

    @Mock
    private User user;

    @Mock
    private Room room;

    private final LocalDateTime BEGIN_DATE = LocalDateTime.of(2026, 11, 30, 11, 0, 0);

    private final LocalDateTime END_DATE = LocalDateTime.of(2026, 11, 30, 11, 0, 0);

    @Test
    void shouldSetReservationStatusForCanceled() {
        Reservation reservation = new Reservation(BEGIN_DATE, END_DATE, user, room, 10, ReservationStatus.ACTIVE);

        reservation.cancelReservation();

        assertEquals(
                ReservationStatus.CANCELED,
                reservation.getStatus()
        );
    }

    @Test
    void shouldThrowExceptionWhenReservationIsAlreadyCanceled() {
        Reservation reservation = new Reservation(BEGIN_DATE, END_DATE, user, room, 10, ReservationStatus.CANCELED);

        assertThrows(
                StatusException.class,
                reservation::cancelReservation
        );
    }
}