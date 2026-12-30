package br.com.kairo.domain.identidade;

public class MembroJaExisteException extends RuntimeException {

  public MembroJaExisteException() {
    super("Usuário já participa do espaço");
  }
}
