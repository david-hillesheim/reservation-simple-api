package com.alura.avaliacao_pratica.model;

import java.time.LocalDateTime;
import java.util.List;

public class Reservation {
    private Long id;

    // Data e horário de início da reserva
    private LocalDateTime reservationBeginDate;

    // Data e horário do fim da reserva
    private LocalDateTime reservationEndDate;
    private List<User> reservationUsers;
}