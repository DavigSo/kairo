package br.com.kairo.domain.shared;

/** Dia do mês de 1 a 31, sem saber a qual mês pertence (ver {@link AjustadorDeDia}). */
public record DiaDoMes(int valor) implements Comparable<DiaDoMes> {

  public static final int PRIMEIRO = 1;
  public static final int ULTIMO_POSSIVEL = 31;

  public DiaDoMes {
    if (valor < PRIMEIRO || valor > ULTIMO_POSSIVEL) {
      throw new IllegalArgumentException("dia do mês deve estar entre 1 e 31: " + valor);
    }
  }

  public static DiaDoMes de(int valor) {
    return new DiaDoMes(valor);
  }

  @Override
  public int compareTo(DiaDoMes outro) {
    return Integer.compare(valor, outro.valor);
  }
}
