package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class RoomTest {

    @Test
    void shouldDeactivateRoom() {
        Room room = new Room(new RoomRequestDto("Sala-01", 20), RoomStatus.ACTIVE);

        room.deactivateRoom();

        assertEquals(
                RoomStatus.INACTIVE,
                room.getStatus()
        );
    }

    @Test
    void shouldThrowExceptionWhenRoomIsAlreadyDeactivated() {
        Room room = new Room(new RoomRequestDto("Sala-01", 20), RoomStatus.INACTIVE);

        assertThrows(
                StatusException.class,
                room::deactivateRoom
        );
    }

    @Test
    void shouldActivateRoom() {
        Room room = new Room(new RoomRequestDto("Sala-01", 20), RoomStatus.INACTIVE);

        room.activateRoom();

        assertEquals(
                RoomStatus.ACTIVE,
                room.getStatus()
        );
    }

    @Test
    void shouldThrowExceptionWhenRoomIsAlreadyActivated() {
        Room room = new Room(new RoomRequestDto("Sala-01", 20), RoomStatus.ACTIVE);

        assertThrows(
                StatusException.class,
                room::activateRoom
        );
    }
}