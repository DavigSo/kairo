package br.com.kairo.domain.shared;

import java.time.LocalDate;

/** Dia inexistente no mês (ex.: 31 em fevereiro) vira o último dia do mês. */
public class AjustadorUltimoDiaDoMes implements AjustadorDeDia {

  @Override
  public LocalDate ajustar(Competencia competencia, DiaDoMes dia) {
    int ultimoDia = competencia.valor().lengthOfMonth();
    return competencia.valor().atDay(Math.min(dia.valor(), ultimoDia));
  }
}
