package com.alura.avaliacao_pratica.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ResponseError(
   HttpStatus httpStatus,
   String messsage,
   LocalDateTime errorTime
) {}
