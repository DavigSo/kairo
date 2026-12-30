package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.List;

/** Compromissos que terminam em {@code ultimoMes}; a partir de {@code aPartirDe} sobra mais. */
public record EventoLiberacao(
    Competencia ultimoMes, Competencia aPartirDe, List<String> compromissos, Money valorMensal) {

  public EventoLiberacao {
    compromissos = List.copyOf(compromissos);
  }
}
