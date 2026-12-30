package br.com.kairo.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void normalizaParaDuasCasasComHalfEven() {
    assertThat(Money.de("10").valor()).isEqualByComparingTo("10.00");
    assertThat(Money.de("10").valor().scale()).isEqualTo(2);
    assertThat(Money.de("0.125").valor()).isEqualByComparingTo("0.12");
    assertThat(Money.de("0.135").valor()).isEqualByComparingTo("0.14");
  }

  @Test
  void somaESubtraiSemPerderPrecisao() {
    assertThat(Money.de("0.10").somar(Money.de("0.20"))).isEqualTo(Money.de("0.30"));
    assertThat(Money.de("10.00").subtrair(Money.de("12.50"))).isEqualTo(Money.de("-2.50"));
  }

  @Test
  void vezesNegarEComparacoes() {
    assertThat(Money.de("33.33").vezes(3)).isEqualTo(Money.de("99.99"));
    assertThat(Money.de("5").negar().ehNegativo()).isTrue();
    assertThat(Money.ZERO.ehZero()).isTrue();
    assertThat(Money.de("1").ehPositivo()).isTrue();
    assertThat(Money.de("2").maiorQue(Money.de("1"))).isTrue();
    assertThat(Money.de("1").menorQue(Money.de("2"))).isTrue();
  }

  @Test
  void aplicaPercentual() {
    assertThat(Money.de("1000").aplicar(Percentual.de("30"))).isEqualTo(Money.de("300"));
    assertThat(Money.de("100.01").aplicar(Percentual.de("50"))).isEqualTo(Money.de("50.00"));
  }

  @Test
  void somaDeUmaLista() {
    assertThat(Money.somaDe(List.of(Money.de("1.10"), Money.de("2.20"))))
        .isEqualTo(Money.de("3.30"));
    assertThat(Money.somaDe(List.of())).isEqualTo(Money.ZERO);
  }

  @Test
  void dividirEntregaCentavosSobrandoParaAsPrimeirasPartes() {
    assertThat(Money.de("100.00").dividir(3))
        .containsExactly(Money.de("33.34"), Money.de("33.33"), Money.de("33.33"));
    assertThat(Money.de("0.02").dividir(3))
        .containsExactly(Money.de("0.01"), Money.de("0.01"), Money.de("0.00"));
  }

  @Test
  void dividirRejeitaZeroPartes() {
    assertThatThrownBy(() -> Money.de("1").dividir(0)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rateioPorMaioresRestos() {
    // 100,00 em 33,33 / 33,33 / 33,34 -> o maior resto fica com o terceiro
    var partes = Money.de("100.00").ratear(pcts("33.33", "33.33", "33.34"));
    assertThat(partes).containsExactly(Money.de("33.33"), Money.de("33.33"), Money.de("33.34"));

    // 0,10 em 50/25/25 -> exatos 5,0 / 2,5 / 2,5 centavos; empate de resto vai pela ordem
    var pequenas = Money.de("0.10").ratear(pcts("50", "25", "25"));
    assertThat(pequenas).containsExactly(Money.de("0.05"), Money.de("0.03"), Money.de("0.02"));
  }

  @Test
  void rateioDeValorNegativoMantemOSinal() {
    var partes = Money.de("-100.00").ratear(pcts("70", "30"));
    assertThat(partes).containsExactly(Money.de("-70.00"), Money.de("-30.00"));
  }

  @Test
  void rateioExigeSomaCem() {
    assertThatThrownBy(() -> Money.de("10").ratear(pcts("50", "40")))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("100%");
    assertThatThrownBy(() -> Money.de("10").ratear(List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void somaDasPartesSempreIgualAoTotal() {
    var random = new Random(42);
    for (int i = 0; i < 2_000; i++) {
      Money total = Money.deCentavos(random.nextInt(2_000_000) - 1_000_000);
      int partes = 1 + random.nextInt(7);

      assertThat(Money.somaDe(total.dividir(partes))).isEqualTo(total);
      assertThat(Money.somaDe(total.ratear(percentuaisAleatorios(random, partes))))
          .isEqualTo(total);
    }
  }

  @Test
  void toStringLegivel() {
    assertThat(Money.de("12.5")).hasToString("R$ 12.50");
  }

  @Test
  void deCentavos() {
    assertThat(Money.deCentavos(1234).valor()).isEqualByComparingTo(new BigDecimal("12.34"));
  }

  private static List<Percentual> pcts(String... valores) {
    return java.util.Arrays.stream(valores).map(Percentual::de).toList();
  }

  private static List<Percentual> percentuaisAleatorios(Random random, int partes) {
    int[] cortes = new int[partes + 1];
    cortes[partes] = 10_000;
    for (int i = 1; i < partes; i++) {
      cortes[i] = random.nextInt(10_001);
    }
    java.util.Arrays.sort(cortes);
    var resultado = new java.util.ArrayList<Percentual>();
    for (int i = 0; i < partes; i++) {
      resultado.add(new Percentual(BigDecimal.valueOf(cortes[i + 1] - cortes[i], 2)));
    }
    return resultado;
  }
}
