package br.com.kairo.adapters.in.web;

import java.time.DateTimeException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

  @ExceptionHandler({IllegalArgumentException.class, DateTimeException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  void entradaInvalida() {}
}
