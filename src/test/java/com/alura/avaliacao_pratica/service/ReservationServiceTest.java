package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

//  - reserva válida é salva;
//  - datas iguais, ou início depois do fim, são rejeitadas;
//  - fora do horário de 8h às 22h é rejeitada;
//  - sobreposição com reserva ativa é rejeitada;
//  - sobreposição com reserva cancelada é permitida;
//  - capacidade excedida e sala inativa lançam exceção.


@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @Mock
    private User user;


    @Test
    public void shouldSaveReservationForValidReservation() {
        Reservation reservation = new Reservation(
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2),

        )
    }
}