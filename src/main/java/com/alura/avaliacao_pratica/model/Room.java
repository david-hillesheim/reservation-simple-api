package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private Integer capacity;

    private RoomStatus status;

    @OneToMany(mappedBy = "room")
    private List<Reservation> reservations;

    public Room(String name, Integer capacity, List<Reservation> reservations, RoomStatus status) {
        this.name = name;
        this.capacity = capacity;
        this.reservations = reservations;
        this.status = RoomStatus.ATIVA;
    }

    public Room() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void setReservations(List<Reservation> reservations) {
        this.reservations = reservations;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public void setStatus(RoomStatus status) {
        this.status = status;
    }
}