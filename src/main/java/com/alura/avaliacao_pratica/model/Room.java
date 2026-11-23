package com.alura.avaliacao_pratica.model;

import java.util.List;

public class Room {
    private Long id;
    private String name;
    private Integer capacity;
    private List<Reservation> reservations;
}
