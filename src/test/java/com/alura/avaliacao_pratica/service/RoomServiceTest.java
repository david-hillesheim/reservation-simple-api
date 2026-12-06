package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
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
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
public class RoomServiceTest {

    @InjectMocks
    private RoomService roomService;

    @Mock
    private RoomRepository roomRepository;

    @Captor
    private ArgumentCaptor<Room> roomCaptor;

    @Test
    void shouldSaveRoomForValidRoom() {
        Room room = new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE);

        given(roomRepository.save(any(Room.class)))
                .willAnswer(invocation -> invocation.getArgument(0));
    }
}