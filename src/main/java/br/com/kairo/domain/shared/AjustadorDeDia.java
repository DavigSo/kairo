package br.com.kairo.domain.shared;

import java.time.LocalDate;

/**
 * Converte um dia do mês numa data real da competência. Ponto de extensão para dias úteis e
 * feriados.
 */
public interface AjustadorDeDia {

  LocalDate ajustar(Competencia competencia, DiaDoMes dia);
}
