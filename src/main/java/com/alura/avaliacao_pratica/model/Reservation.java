package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime beginDate;

    private LocalDateTime endDate;

    private Integer numberOfPeople;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    public boolean isValidDates(LocalDateTime beginDate, LocalDateTime endDate) {
        List<Reservation> invalidDates = room.getReservations().stream()
                .filter(r -> validateDate(beginDate, endDate, r.getBeginDate(), r.getEndDate()))
                .toList();
        return invalidDates.isEmpty();
    }

    public boolean validateDate(
            LocalDateTime beginA,
            LocalDateTime endA,
            LocalDateTime beginB,
            LocalDateTime endB
    ) {
        return beginA.isBefore(endB) && beginB.isBefore(endA);
    }

    public boolean isValidDateInterval(LocalDateTime beginDate, LocalDateTime endDate) {
        if (!beginDate.toLocalDate().equals(endDate.toLocalDate())){
            return false;
        }
        return beginDate.toLocalTime().isAfter(LocalTime.of(8, 0)) &&
               endDate.toLocalTime().isBefore(LocalTime.of(22, 0));
    }

    public Reservation(LocalDateTime beginDate, LocalDateTime endDate, User user, Room room, Integer numberOfPeople) {
        if (!isValidDates(beginDate, endDate) && !isValidDateInterval(beginDate, endDate)) {
            throw new RuntimeException("Datas inválidas!");
        }

        this.beginDate = beginDate;
        this.endDate = endDate;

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

    public LocalDateTime getBeginDate() {
        return beginDate;
    }

    public void setBeginDate(LocalDateTime beginDate) {
        this.beginDate = beginDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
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