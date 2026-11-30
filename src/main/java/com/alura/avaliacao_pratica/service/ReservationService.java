package com.alura.avaliacao_pratica.service;

import com.alura.avaliacao_pratica.dto.reservation.ReservationRequestDto;
import com.alura.avaliacao_pratica.dto.reservation.ReservationResponseDto;
import com.alura.avaliacao_pratica.exception.NotFoundException;
import com.alura.avaliacao_pratica.exception.ReservationException;
import com.alura.avaliacao_pratica.model.Reservation;
import com.alura.avaliacao_pratica.model.Room;
import com.alura.avaliacao_pratica.model.User;
import com.alura.avaliacao_pratica.model.enums.RoomStatus;
import com.alura.avaliacao_pratica.repository.ReservationRepository;
import com.alura.avaliacao_pratica.repository.RoomRepository;
import com.alura.avaliacao_pratica.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository repository, RoomRepository roomRepository, UserRepository userRepository) {
        this.repository = repository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public boolean isValidDates(LocalDateTime beginDate, LocalDateTime endDate, Room room) {
        List<Reservation> invalidDates = room.getReservations().stream()
                .filter(r -> hasOverlap(beginDate, endDate, r.getBeginDate(), r.getEndDate()))
                .toList();
        return invalidDates.isEmpty();
    }

    public boolean hasOverlap(
            LocalDateTime beginA,
            LocalDateTime endA,
            LocalDateTime beginB,
            LocalDateTime endB
    ) {
        return beginA.isBefore(endB) && beginB.isBefore(endA);
    }

    public boolean isValidDateInterval(LocalDateTime beginDate, LocalDateTime endDate) {
        return  beginDate.isBefore(endDate) &&
                beginDate.toLocalDate().equals(endDate.toLocalDate()) &&
                !beginDate.toLocalTime().isBefore(LocalTime.of(8, 0)) &&
                !endDate.toLocalTime().isAfter(LocalTime.of(22, 0));
    }

    public ReservationResponseDto save(ReservationRequestDto requestDto) {
        Room room = roomRepository.findById(requestDto.roomId())
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + requestDto.roomId()));
        User user = userRepository.findById(requestDto.userId())
                .orElseThrow(() -> new NotFoundException("Nenhum usuário encontrado para o id: " + requestDto.roomId()));

        if (
                !isValidDates(requestDto.beginDate(), requestDto.endDate(), room) ||
                        !isValidDateInterval(requestDto.beginDate(), requestDto.endDate())
        ) {
            throw new ReservationException("Datas inválidas!");
        }

        if (requestDto.numberOfPeople() > room.getCapacity()) {
            throw new ReservationException("Capacidade maior que a disponível para a sala!");
        }

        if (room.getStatus() == RoomStatus.INATIVA) {
            throw new ReservationException("A sala está inativa no momento!");
        }
        repository.save(new Reservation(
                requestDto.beginDate(),
                requestDto.endDate(),
                user,
                room,
                requestDto.numberOfPeople()
        ));
        return new ReservationResponseDto(
                requestDto.beginDate(),
                requestDto.endDate(),
                requestDto.numberOfPeople()
        );
    }

    public List<ReservationResponseDto> findAll() {
        return repository.findAll().stream()
                .map(r -> new ReservationResponseDto(
                        r.getBeginDate(),
                        r.getEndDate(),
                        r.getNumberOfPeople()
                )).toList();
    }

    public ReservationResponseDto findById(Long id) {
        Reservation reservation = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma reserva encontrada para o id: " + id));

        return new ReservationResponseDto(
                reservation.getBeginDate(),
                reservation.getEndDate(),
                reservation.getNumberOfPeople()
        );
    }

    public ReservationResponseDto update(Long id, ReservationRequestDto requestDto) {
        Reservation updatedReservation = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nenhuma reserva encontrada para o id: " + id));

        Room room = roomRepository.findById(requestDto.roomId())
                .orElseThrow(() -> new NotFoundException("Nenhuma sala encontrada para o id: " + requestDto.roomId()));

        User user = userRepository.findById(requestDto.userId())
                .orElseThrow(() -> new NotFoundException("Nenhum usuário encontrado para o id: " + requestDto.roomId()));

        if (
                !isValidDates(requestDto.beginDate(), requestDto.endDate(), room) ||
                        !isValidDateInterval(requestDto.beginDate(), requestDto.endDate())
        ) {
            throw new RuntimeException("Datas inválidas!");
        }

        if (requestDto.numberOfPeople() > room.getCapacity()) {
            throw new RuntimeException("Capacidade maior que a disponível para a sala!");
        }

        if (room.getStatus() == RoomStatus.INATIVA) {
            throw new RuntimeException("A sala está inativa no momento!");
        }


        updatedReservation.setBeginDate(requestDto.beginDate());
        updatedReservation.setEndDate(requestDto.endDate());
        updatedReservation.setRoom(room);
        updatedReservation.setUser(user);
        updatedReservation.setNumberOfPeople(requestDto.numberOfPeople());

        repository.save(updatedReservation);

        return new ReservationResponseDto(
                updatedReservation.getBeginDate(),
                updatedReservation.getEndDate(),
                updatedReservation.getNumberOfPeople()
        );
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}