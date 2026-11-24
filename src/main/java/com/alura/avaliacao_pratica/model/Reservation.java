package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

public class Reservation {
    private Long id;

    private LocalDateTime reservationBeginDate;

    private LocalDateTime reservationEndDate;

    private Integer numberOfPeople;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    public boolean isValidDates() {
        if (
                (reservationBeginDate.isBefore(LocalDateTime.now())) ||
                (reservationEndDate.isBefore(LocalDateTime.now())) ||
                (reservationEndDate.isBefore(reservationBeginDate))
        ){
            throw new RuntimeException("Datas inválidas!");
        }
        room.getReservations().stream()
                .forEach(r -> {
                    if (r.get)
                });
        return true;
    }

    public Reservation(LocalDateTime reservationBeginDate, LocalDateTime reservationEndDate, User user, Room room, Integer numberOfPeople) {
        if (isValidDates()) {
            this.reservationBeginDate = reservationBeginDate;
            this.reservationEndDate = reservationEndDate;
        }

        if (numberOfPeople > room.getCapacity()) {
            throw new RuntimeException("Capacidade maior que a disponível para a sala!");
        }

        this.numberOfPeople = numberOfPeople;

        if (room.getStatus() == RoomStatus.INATIVA) {
            throw new RuntimeException("A sala está inativa no momento!");
        }
        this.room = room;
        this.user = user;
    }

    public Reservation() {
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getReservationBeginDate() {
        return reservationBeginDate;
    }

    public void setReservationBeginDate(LocalDateTime reservationBeginDate) {
        this.reservationBeginDate = reservationBeginDate;
    }

    public LocalDateTime getReservationEndDate() {
        return reservationEndDate;
    }

    public void setReservationEndDate(LocalDateTime reservationEndDate) {
        this.reservationEndDate = reservationEndDate;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
}