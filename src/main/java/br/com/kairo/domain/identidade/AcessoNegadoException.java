package br.com.kairo.domain.identidade;

public class AcessoNegadoException extends RuntimeException {

  public AcessoNegadoException(String mensagem) {
    super(mensagem);
  }
}
