package br.com.kairo.domain.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/** Valor monetário em BRL: sempre BigDecimal com escala 2 e arredondamento HALF_EVEN. */
public record Money(BigDecimal valor) implements Comparable<Money> {

  public static final int ESCALA = 2;
  public static final RoundingMode ARREDONDAMENTO = RoundingMode.HALF_EVEN;
  public static final Money ZERO = new Money(BigDecimal.ZERO);

  private static final BigDecimal CENTAVOS_POR_REAL = BigDecimal.valueOf(100);

  public Money {
    Objects.requireNonNull(valor, "valor é obrigatório");
    valor = valor.setScale(ESCALA, ARREDONDAMENTO);
  }

  public static Money de(String texto) {
    return new Money(new BigDecimal(texto));
  }

  public static Money de(BigDecimal valor) {
    return new Money(valor);
  }

  public static Money deCentavos(long centavos) {
    return new Money(BigDecimal.valueOf(centavos, ESCALA));
  }

  public Money somar(Money outro) {
    return new Money(valor.add(outro.valor));
  }

  public Money subtrair(Money outro) {
    return new Money(valor.subtract(outro.valor));
  }

  public Money negar() {
    return new Money(valor.negate());
  }

  public Money vezes(int quantidade) {
    return new Money(valor.multiply(BigDecimal.valueOf(quantidade)));
  }

  public Money aplicar(Percentual percentual) {
    return new Money(valor.multiply(percentual.fracao()));
  }

  public boolean ehNegativo() {
    return valor.signum() < 0;
  }

  public boolean ehZero() {
    return valor.signum() == 0;
  }

  public boolean ehPositivo() {
    return valor.signum() > 0;
  }

  public boolean maiorQue(Money outro) {
    return compareTo(outro) > 0;
  }

  public boolean menorQue(Money outro) {
    return compareTo(outro) < 0;
  }

  public static Money somaDe(Iterable<Money> valores) {
    Money total = ZERO;
    for (Money m : valores) {
      total = total.somar(m);
    }
    return total;
  }

  public static Money mediaDe(List<Money> valores) {
    if (valores.isEmpty()) {
      throw new IllegalArgumentException("média exige ao menos um valor");
    }
    BigDecimal quantidade = BigDecimal.valueOf(valores.size());
    return new Money(somaDe(valores).valor().divide(quantidade, ESCALA, ARREDONDAMENTO));
  }

  /** Divide em partes iguais; os centavos que sobram vão para as primeiras partes. */
  public List<Money> dividir(int partes) {
    if (partes < 1) {
      throw new IllegalArgumentException("número de partes deve ser >= 1");
    }
    var pesos = IntStream.range(0, partes).mapToObj(i -> BigDecimal.ONE).toList();
    return distribuir(pesos);
  }

  /**
   * Rateia pelo método dos maiores restos: a soma das partes é sempre igual ao total. Empate de
   * resto é decidido pela ordem da lista.
   */
  public List<Money> ratear(List<Percentual> percentuais) {
    if (percentuais.isEmpty()) {
      throw new IllegalArgumentException("rateio exige ao menos uma parte");
    }
    BigDecimal soma =
        percentuais.stream().map(Percentual::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
    if (soma.compareTo(Percentual.CEM.valor()) != 0) {
      throw new IllegalArgumentException("rateio deve somar 100%, soma atual: " + soma + "%");
    }
    return distribuir(percentuais.stream().map(Percentual::valor).toList());
  }

  private List<Money> distribuir(List<BigDecimal> pesos) {
    long totalCentavos = valor.multiply(CENTAVOS_POR_REAL).abs().longValueExact();
    BigDecimal pesoTotal = pesos.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    int sinal = valor.signum() < 0 ? -1 : 1;

    long[] base = new long[pesos.size()];
    BigDecimal[] resto = new BigDecimal[pesos.size()];
    long distribuido = 0;
    for (int i = 0; i < pesos.size(); i++) {
      BigDecimal exato =
          BigDecimal.valueOf(totalCentavos)
              .multiply(pesos.get(i))
              .divide(pesoTotal, 20, RoundingMode.DOWN);
      base[i] = exato.setScale(0, RoundingMode.DOWN).longValueExact();
      resto[i] = exato.subtract(BigDecimal.valueOf(base[i]));
      distribuido += base[i];
    }

    long sobra = totalCentavos - distribuido;
    List<Integer> ordem = new ArrayList<>(IntStream.range(0, pesos.size()).boxed().toList());
    ordem.sort(Comparator.comparing((Integer i) -> resto[i]).reversed().thenComparing(i -> i));
    for (int k = 0; k < sobra; k++) {
      base[ordem.get(k)]++;
    }

    return IntStream.range(0, base.length).mapToObj(i -> deCentavos(sinal * base[i])).toList();
  }

  @Override
  public int compareTo(Money outro) {
    return valor.compareTo(outro.valor);
  }

  @Override
  public String toString() {
    return "R$ " + valor.toPlainString();
  }
}
