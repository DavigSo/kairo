package br.com.kairo.domain.divida;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import org.junit.jupiter.api.Test;

class PriceTest {

  @Test
  void calculaParcelaFixaComJurosCompostos() {
    assertThat(Price.parcela(Money.de("1000.00"), Percentual.de("2"), 12))
        .isEqualTo(Money.de("94.56"));
  }

  @Test
  void semJurosDivideOPrincipal() {
    assertThat(Price.parcela(Money.de("100.00"), Percentual.ZERO, 3)).isEqualTo(Money.de("33.33"));
  }

  @Test
  void rejeitaEntradasInvalidas() {
    assertThatThrownBy(() -> Price.parcela(Money.ZERO, Percentual.de("2"), 3))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Price.parcela(Money.de("10.00"), Percentual.de("2"), 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
