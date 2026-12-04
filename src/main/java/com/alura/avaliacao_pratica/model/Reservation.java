package com.alura.avaliacao_pratica.model;

import com.alura.avaliacao_pratica.exception.ReservationException;
import com.alura.avaliacao_pratica.exception.StatusException;
import com.alura.avaliacao_pratica.model.enums.ReservationStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime beginDate;

    private LocalDateTime endDate;

    private Integer numberOfPeople;

    private ReservationStatus status;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;

    public Reservation(LocalDateTime beginDate, LocalDateTime endDate, User user, Room room, Integer numberOfPeople, ReservationStatus status) {
        this.beginDate = beginDate;
        this.endDate = endDate;
        this.user = user;
        this.room = room;
        this.numberOfPeople = numberOfPeople;
        this.status = status;
    }

    public Reservation(Long id, LocalDateTime beginDate, LocalDateTime endDate, User user, Room room, Integer numberOfPeople, ReservationStatus status) {
        this.id = id;
        this.beginDate = beginDate;
        this.endDate = endDate;
        this.user = user;
        this.room = room;
        this.numberOfPeople = numberOfPeople;
        this.status = status;
    }

    public Reservation() {
    }

    public void cancelReservation() {
        if (this.status == ReservationStatus.CANCELED) {
            throw new StatusException("Não é possível cancelar uma reserva que já está cancelada!");
        }

        this.status = ReservationStatus.CANCELED;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getNumberOfPeople() {
        return numberOfPeople;
    }

    public void setNumberOfPeople(Integer numberOfPeople) {
        this.numberOfPeople = numberOfPeople;
    }

    public ReservationStatus getStatus() {
        return status;
    }
}