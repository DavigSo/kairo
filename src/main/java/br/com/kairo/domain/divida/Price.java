package br.com.kairo.domain.divida;

import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.math.BigDecimal;
import java.math.MathContext;

/** Tabela Price: parcelas iguais com juros compostos sobre o saldo devedor. */
public final class Price {

  private Price() {}

  /** Valor da parcela fixa de {@code principal} em {@code parcelas} vezes à taxa mensal dada. */
  public static Money parcela(Money principal, Percentual taxaMensal, int parcelas) {
    if (!principal.ehPositivo()) {
      throw new IllegalArgumentException("o principal deve ser positivo");
    }
    if (parcelas < 1) {
      throw new IllegalArgumentException("o número de parcelas deve ser >= 1");
    }
    if (taxaMensal.valor().signum() == 0) {
      return Money.de(
          principal
              .valor()
              .divide(BigDecimal.valueOf(parcelas), Money.ESCALA, Money.ARREDONDAMENTO));
    }
    BigDecimal i = taxaMensal.fracao();
    BigDecimal fator =
        BigDecimal.ONE.subtract(BigDecimal.ONE.add(i).pow(-parcelas, MathContext.DECIMAL128));
    return Money.de(principal.valor().multiply(i).divide(fator, MathContext.DECIMAL128));
  }
}
