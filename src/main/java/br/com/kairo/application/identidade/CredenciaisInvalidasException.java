package br.com.kairo.application.identidade;

public class CredenciaisInvalidasException extends RuntimeException {

  public CredenciaisInvalidasException() {
    super("Credenciais inválidas");
  }
}
