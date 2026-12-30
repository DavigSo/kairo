package br.com.kairo.application.identidade;

public class EmailJaCadastradoException extends RuntimeException {

  public EmailJaCadastradoException() {
    super("E-mail já cadastrado");
  }
}
