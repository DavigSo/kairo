package br.com.kairo.domain.despesa;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.Objects;

/** Valor extra de um mês com observação própria; texto e valor nunca se misturam. */
public record AjusteDespesa(Competencia competencia, Money valor, String observacao) {

  public AjusteDespesa {
    Objects.requireNonNull(competencia, "competência é obrigatória");
    Objects.requireNonNull(valor, "valor é obrigatório");
    observacao = observacao == null ? "" : observacao.strip();
  }
}
