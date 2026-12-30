package br.com.kairo.domain.projecao;

public enum Natureza {
  RECEITA,
  FIXA,
  FATURA,
  ACORDO,
  PARCELA_DIVIDA,
  AVULSO;

  public boolean ehEntrada() {
    return this == RECEITA;
  }
}
