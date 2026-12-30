package br.com.kairo.domain.projecao;

/** Em ordem de gravidade: a pior vence quando várias regras se aplicam. */
public enum StatusMes {
  VERDE,
  AMARELO,
  VERMELHO;

  public static StatusMes pior(StatusMes a, StatusMes b) {
    return a.compareTo(b) >= 0 ? a : b;
  }
}
