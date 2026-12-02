package com.alura.avaliacao_pratica.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ReservationException.class)
    public ResponseEntity<ResponseError> reservationException(ReservationException ex) {
        ResponseError response = new ResponseError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity
                .status(response.httpStatus())
                .body(response);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ResponseError> notFoundException(NotFoundException ex) {
        ResponseError response = new ResponseError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                LocalDateTime.now()
        );
        return ResponseEntity
                .status(response.httpStatus())
                .body(response);
    }

    @ExceptionHandler(StatusException.class)
    public ResponseEntity<ResponseError> statusException(StatusException ex) {
        ResponseError response = new ResponseError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                LocalDateTime.now()
        );

        return ResponseEntity
                .status(response.httpStatus())
                .body(response);
    }
}