package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.Objects;
import java.util.Optional;

/** Limites de saúde financeira, configuráveis pelo usuário. */
public record ConfiguracaoSaude(
    Percentual limiteParcelasAlerta,
    Percentual limiteParcelasCritico,
    Percentual limiteComprometimentoTotal,
    Optional<Money> metaGastoMensal) {

  public ConfiguracaoSaude {
    Objects.requireNonNull(limiteParcelasAlerta);
    Objects.requireNonNull(limiteParcelasCritico);
    Objects.requireNonNull(limiteComprometimentoTotal);
    Objects.requireNonNull(metaGastoMensal);
    if (limiteParcelasAlerta.maiorQue(limiteParcelasCritico)) {
      throw new IllegalArgumentException("o limite de alerta não pode passar do limite crítico");
    }
  }

  /** Padrões recomendados: parcelas 30% / 50% e comprometimento total 80%, sem meta de gasto. */
  public static ConfiguracaoSaude padrao() {
    return new ConfiguracaoSaude(
        Percentual.de(30), Percentual.de(50), Percentual.de(80), Optional.empty());
  }

  public ConfiguracaoSaude comMetaDeGasto(Money meta) {
    return new ConfiguracaoSaude(
        limiteParcelasAlerta, limiteParcelasCritico, limiteComprometimentoTotal, Optional.of(meta));
  }
}
