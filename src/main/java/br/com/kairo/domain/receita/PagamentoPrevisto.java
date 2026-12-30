package br.com.kairo.domain.receita;

import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.Objects;

/** Um recebimento previsto no mês (ex.: metade do salário no dia 15). */
public record PagamentoPrevisto(DiaDoMes dia, Money valor) {

  public PagamentoPrevisto {
    Objects.requireNonNull(dia, "dia é obrigatório");
    Objects.requireNonNull(valor, "valor é obrigatório");
    if (valor.ehNegativo()) {
      throw new IllegalArgumentException("valor do recebimento não pode ser negativo");
    }
  }
}
