package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.dto.room.RoomRequestDto;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import jakarta.persistence.*;

import java.util.ArrayList;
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
    private List<Reservation> reservations = new ArrayList<>();

    public Room(RoomRequestDto requestDto, RoomStatus status) {
        this.name = requestDto.name();
        this.capacity = requestDto.capacity();
        this.status = status;
    }

    public Room() {
    }

    public void deactivateRoom() {
        if (this.status == RoomStatus.INACTIVE){
            throw new StatusException("Não é possível desativar uma sala que já está desativada!");
        }
        this.status = RoomStatus.INACTIVE;
    }

    public void activateRoom() {
        if (this.status == RoomStatus.ACTIVE){
            throw new StatusException("Não é possível ativar uma sala que já está ativada!");
        }
        this.status = RoomStatus.ACTIVE;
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