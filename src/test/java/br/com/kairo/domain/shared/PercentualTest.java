package br.com.kairo.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PercentualTest {

  @Test
  void normalizaEscalaEAceitaMaisDeCem() {
    assertThat(Percentual.de("30").valor().scale()).isEqualTo(2);
    assertThat(Percentual.de("120.5")).isEqualTo(Percentual.de("120.50"));
  }

  @Test
  void rejeitaNegativo() {
    assertThatThrownBy(() -> Percentual.de("-1")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void fracaoEmPercentualInteiro() {
    assertThat(Percentual.de(30).fracao()).isEqualByComparingTo("0.30");
    assertThat(Percentual.CEM.fracao()).isEqualByComparingTo("1");
  }

  @Test
  void razaoEntreValores() {
    assertThat(Percentual.razao(Money.de("300"), Money.de("1000"))).isEqualTo(Percentual.de(30));
    assertThat(Percentual.razao(Money.de("1"), Money.de("3"))).isEqualTo(Percentual.de("33.33"));
    assertThat(Percentual.razao(Money.de("1500"), Money.de("1000"))).isEqualTo(Percentual.de(150));
  }

  @Test
  void razaoExigeBasePositiva() {
    assertThatThrownBy(() -> Percentual.razao(Money.de("1"), Money.ZERO))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void somaEComparacoes() {
    assertThat(Percentual.de(50).somar(Percentual.de(30))).isEqualTo(Percentual.de(80));
    assertThat(Percentual.de(51).maiorQue(Percentual.de(50))).isTrue();
    assertThat(Percentual.de(50).menorOuIgual(Percentual.de(50))).isTrue();
    assertThat(Percentual.de(50).maiorQue(Percentual.de(50))).isFalse();
    assertThat(Percentual.de(30)).hasToString("30.00%");
  }
}
