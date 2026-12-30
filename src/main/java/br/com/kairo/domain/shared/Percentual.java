package br.com.kairo.domain.shared;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

/**
 * Percentual não negativo com 2 casas (ex.: 30,00). Pode passar de 100, como em comprometimento.
 */
public record Percentual(BigDecimal valor) implements Comparable<Percentual> {

  public static final Percentual ZERO = new Percentual(BigDecimal.ZERO);
  public static final Percentual CEM = new Percentual(BigDecimal.valueOf(100));

  public Percentual {
    Objects.requireNonNull(valor, "valor é obrigatório");
    valor = valor.setScale(Money.ESCALA, Money.ARREDONDAMENTO);
    if (valor.signum() < 0) {
      throw new IllegalArgumentException("percentual não pode ser negativo: " + valor);
    }
  }

  public static Percentual de(String texto) {
    return new Percentual(new BigDecimal(texto));
  }

  public static Percentual de(int inteiro) {
    return new Percentual(BigDecimal.valueOf(inteiro));
  }

  /** Quanto {@code parte} representa de {@code base}; a base precisa ser positiva. */
  public static Percentual razao(Money parte, Money base) {
    if (!base.ehPositivo()) {
      throw new IllegalArgumentException("a base da razão deve ser positiva");
    }
    return new Percentual(
        parte.valor().multiply(CEM.valor()).divide(base.valor(), MathContext.DECIMAL128));
  }

  /** O percentual como fração (30,00% vira 0,3000). */
  public BigDecimal fracao() {
    return valor.movePointLeft(2);
  }

  public Percentual somar(Percentual outro) {
    return new Percentual(valor.add(outro.valor));
  }

  public boolean maiorQue(Percentual outro) {
    return compareTo(outro) > 0;
  }

  public boolean menorOuIgual(Percentual outro) {
    return compareTo(outro) <= 0;
  }

  @Override
  public int compareTo(Percentual outro) {
    return valor.compareTo(outro.valor);
  }

  @Override
  public String toString() {
    return valor.toPlainString() + "%";
  }
}
