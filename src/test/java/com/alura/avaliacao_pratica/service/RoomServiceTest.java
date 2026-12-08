package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.dto.room.RoomResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import com.alura.avaliacao_pratica.repository.RoomRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class RoomServiceTest {

    @InjectMocks
    private RoomService roomService;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomRequestDto requestDto;

    @Captor
    private ArgumentCaptor<Room> roomCaptor;

    @Test
    void shouldSaveRoomForValidRoom() {
        given(roomRepository.save(any(Room.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        roomService.save(new RoomRequestDto(
                "Sala-01",
                10
        ));

        then(roomRepository).should().save(roomCaptor.capture());
        Room saved = roomCaptor.getValue();

        assertEquals("Sala-01", saved.getName());
        assertEquals(10, saved.getCapacity());
        assertEquals(RoomStatus.ACTIVE, saved.getStatus());
    }

    @Test
    void shouldThrowExceptionForNonexistentRoom() {
        given(roomRepository.findById(100L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> roomService.findById(100L)
        );

        assertEquals(
                "Nenhuma sala encontrada para o id: 100",
                ex.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionForNonexistentRoomUpdate() {
        given(roomRepository.findById(100L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> roomService.update(100L, requestDto)
        );

        assertEquals(
                "Nenhuma sala encontrada para o id: 100",
                ex.getMessage()
        );

        then(roomRepository).should(never()).save(any(Room.class));
    }

    @Test
    void shouldUpdateRoomCorrectly() {
        Room room = new Room(new RoomRequestDto("Sala", 10), RoomStatus.ACTIVE);

        given(roomRepository.findById(1L)).willReturn(Optional.of(room));
        given(roomRepository.save(any(Room.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        roomService.update(1L, new RoomRequestDto("Sala-01", 15));

        then(roomRepository).should().save(roomCaptor.capture());
        Room updated = roomCaptor.getValue();

        assertEquals("Sala-01", updated.getName());
        assertEquals(15, updated.getCapacity());
        assertEquals(RoomStatus.ACTIVE, updated.getStatus());
    }

    @Test
    void shouldThrowExceptionForDeactivatingNonexistentRoom() {
        given(roomRepository.findById(1L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> roomService.deactivateRoom(1L)
        );

        assertEquals(
                "Nenhuma sala encontrada para o id: 1",
                ex.getMessage()
        );

        then(roomRepository).should(never()).save(any(Room.class));
    }

    @Test
    void shouldDeactivateRoomCorrectly() {
        Room room = new Room(new RoomRequestDto("Sala", 10), RoomStatus.ACTIVE);

        given(roomRepository.findById(1L)).willReturn(Optional.of(room));

        ResponseEntity<RoomResponseDto> response = roomService.deactivateRoom(1L);

        RoomResponseDto dto = response.getBody();

        then(roomRepository).should().save(roomCaptor.capture());
        Room roomObject = roomCaptor.getValue();

        assertEquals(RoomStatus.INACTIVE, dto.status());
        assertEquals(RoomStatus.INACTIVE, roomObject.getStatus());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void shouldThrowExceptionForActivatingNonexistingRoom() {
        given(roomRepository.findById(1L)).willReturn(Optional.empty());

        NotFoundException ex = assertThrows(
                NotFoundException.class,
                () -> roomService.activateRoom(1L)
        );

        assertEquals(
                "Nenhuma sala encontrada para o id: 1",
                ex.getMessage()
        );

        then(roomRepository).should(never()).save(any(Room.class));
    }
}