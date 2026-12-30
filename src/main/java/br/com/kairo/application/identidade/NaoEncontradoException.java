package br.com.kairo.application.identidade;

public class NaoEncontradoException extends RuntimeException {

  public NaoEncontradoException(String mensagem) {
    super(mensagem);
  }
}
