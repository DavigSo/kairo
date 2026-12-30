package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.Objects;

/**
 * Uma entrada ou saída de uma competência. A {@code chave} identifica um compromisso com fim
 * previsto (acordo, dívida); é ela que permite detectar quando ele termina.
 */
public record Movimento(
    Natureza natureza,
    String chave,
    String descricao,
    Money valor,
    Money valorEmParcelas,
    DiaDoMes dia) {

  public Movimento {
    Objects.requireNonNull(natureza, "natureza é obrigatória");
    Objects.requireNonNull(descricao, "descrição é obrigatória");
    Objects.requireNonNull(valor, "valor é obrigatório");
    Objects.requireNonNull(valorEmParcelas, "valorEmParcelas é obrigatório");
    Objects.requireNonNull(dia, "dia é obrigatório");
    if (valorEmParcelas.ehNegativo() || valorEmParcelas.maiorQue(valor)) {
      throw new IllegalArgumentException("a parte em parcelas deve estar entre zero e o valor");
    }
  }

  public static Movimento receita(String descricao, Money valor, DiaDoMes dia) {
    return new Movimento(Natureza.RECEITA, null, descricao, valor, Money.ZERO, dia);
  }

  public static Movimento saida(
      Natureza natureza,
      String chave,
      String descricao,
      Money valor,
      Money valorEmParcelas,
      DiaDoMes dia) {
    if (natureza.ehEntrada()) {
      throw new IllegalArgumentException("saída não pode ter natureza de receita");
    }
    return new Movimento(natureza, chave, descricao, valor, valorEmParcelas, dia);
  }

  public boolean ehCompromissoComFim() {
    return chave != null && !natureza.ehEntrada() && valor.ehPositivo();
  }
}
