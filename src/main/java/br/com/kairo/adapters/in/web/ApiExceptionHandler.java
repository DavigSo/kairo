package br.com.kairo.adapters.in.web;

import br.com.kairo.application.identidade.CredenciaisInvalidasException;
import br.com.kairo.application.identidade.EmailJaCadastradoException;
import br.com.kairo.application.identidade.NaoEncontradoException;
import br.com.kairo.domain.identidade.AcessoNegadoException;
import br.com.kairo.domain.identidade.MembroJaExisteException;
import java.time.DateTimeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

  @ExceptionHandler({IllegalArgumentException.class, DateTimeException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  void entradaInvalida() {}

  @ExceptionHandler(CredenciaisInvalidasException.class)
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  void credenciaisInvalidas() {}

  @ExceptionHandler(AcessoNegadoException.class)
  @ResponseStatus(HttpStatus.FORBIDDEN)
  void acessoNegado() {}

  @ExceptionHandler(NaoEncontradoException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  void naoEncontrado() {}

  @ExceptionHandler({
    EmailJaCadastradoException.class,
    MembroJaExisteException.class,
    DataIntegrityViolationException.class
  })
  @ResponseStatus(HttpStatus.CONFLICT)
  void conflito() {}
}
