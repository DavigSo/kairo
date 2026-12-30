package br.com.kairo.domain.acordo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import org.junit.jupiter.api.Test;

class AcordoParceladoTest {

  private static AcordoParcelado acordo(int total, int pagas, Competencia proxima) {
    return new AcordoParcelado(
        "a1", "Rafha", Money.de("400.00"), total, pagas, proxima, DiaDoMes.de(10));
  }

  @Test
  void numeraParcelasConsiderandoAsJaPagas() {
    var a = acordo(10, 2, Competencia.de(2027, 1));

    assertThat(a.movimentosEm(Competencia.de(2026, 12))).isEmpty();
    var m = a.movimentosEm(Competencia.de(2027, 1)).get(0);
    assertThat(m.descricao()).isEqualTo("Acordo Rafha (3/10)");
    assertThat(m.chave()).isEqualTo("a1");
    assertThat(m.valor()).isEqualTo(Money.de("400.00"));
    assertThat(m.valorEmParcelas()).isEqualTo(Money.de("400.00"));
  }

  @Test
  void terminaNaUltimaParcela() {
    var a = acordo(10, 2, Competencia.de(2027, 1));

    assertThat(a.ultimaParcelaEm()).contains(Competencia.de(2027, 8));
    assertThat(a.movimentosEm(Competencia.de(2027, 8))).hasSize(1);
    assertThat(a.movimentosEm(Competencia.de(2027, 9))).isEmpty();
    assertThat(a.parcelasRestantes()).isEqualTo(8);
    assertThat(a.saldoDevedor()).isEqualTo(Money.de("3200.00"));
  }

  @Test
  void acordoQuitadoNaoGeraMovimento() {
    var a = acordo(5, 5, Competencia.de(2027, 1));

    assertThat(a.ultimaParcelaEm()).isEmpty();
    assertThat(a.movimentosEm(Competencia.de(2027, 1))).isEmpty();
  }

  @Test
  void rejeitaDadosInvalidos() {
    var c = Competencia.de(2027, 1);
    assertThatThrownBy(() -> acordo(0, 0, c)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> acordo(5, 6, c)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> acordo(5, -1, c)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () ->
                new AcordoParcelado(
                    "a", "X", Money.ZERO, 5, 0, c, DiaDoMes.de(1)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
