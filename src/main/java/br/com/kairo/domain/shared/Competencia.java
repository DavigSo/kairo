package br.com.kairo.domain.shared;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

/** Mês de referência (ano + mês). */
public record Competencia(YearMonth valor) implements Comparable<Competencia> {

  public Competencia {
    Objects.requireNonNull(valor, "valor é obrigatório");
  }

  public static Competencia de(int ano, int mes) {
    return new Competencia(YearMonth.of(ano, mes));
  }

  /** Aceita o formato ISO "aaaa-mm". */
  public static Competencia de(String texto) {
    return new Competencia(YearMonth.parse(texto));
  }

  public static Competencia de(LocalDate data) {
    return new Competencia(YearMonth.from(data));
  }

  public Competencia mais(int meses) {
    return new Competencia(valor.plusMonths(meses));
  }

  public Competencia menos(int meses) {
    return new Competencia(valor.minusMonths(meses));
  }

  public Competencia proxima() {
    return mais(1);
  }

  public Competencia anterior() {
    return menos(1);
  }

  /** Meses de {@code this} até {@code outra}; negativo se {@code outra} for anterior. */
  public int mesesAte(Competencia outra) {
    return (int) valor.until(outra.valor, java.time.temporal.ChronoUnit.MONTHS);
  }

  public boolean antesDe(Competencia outra) {
    return compareTo(outra) < 0;
  }

  public boolean depoisDe(Competencia outra) {
    return compareTo(outra) > 0;
  }

  /** {@code quantidade} competências consecutivas começando nesta. */
  public List<Competencia> proximas(int quantidade) {
    if (quantidade < 0) {
      throw new IllegalArgumentException("quantidade não pode ser negativa");
    }
    return IntStream.range(0, quantidade).mapToObj(this::mais).toList();
  }

  public int ano() {
    return valor.getYear();
  }

  public int mes() {
    return valor.getMonthValue();
  }

  @Override
  public int compareTo(Competencia outra) {
    return valor.compareTo(outra.valor);
  }

  @Override
  public String toString() {
    return valor.toString();
  }
}
