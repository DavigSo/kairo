package br.com.kairo.domain.despesa;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Estima uma despesa variável pela média dos últimos meses informados antes da competência alvo.
 */
public final class EstimadorMedia3Meses {

  static final int JANELA = 3;

  private EstimadorMedia3Meses() {}

  public static Optional<Money> estimar(Map<Competencia, Money> informados, Competencia alvo) {
    List<Money> recentes =
        informados.entrySet().stream()
            .filter(e -> e.getKey().antesDe(alvo))
            .sorted(Map.Entry.<Competencia, Money>comparingByKey().reversed())
            .limit(JANELA)
            .map(Map.Entry::getValue)
            .toList();
    return recentes.isEmpty() ? Optional.empty() : Optional.of(Money.mediaDe(recentes));
  }
}
