package br.com.kairo.domain.divida;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import org.junit.jupiter.api.Test;

class DividaTest {

  private static Divida divida(String saldo, String taxa, String parcela) {
    return new Divida(
        "d1",
        "Banco",
        Money.de(saldo),
        Percentual.de(taxa),
        Money.de(parcela),
        Competencia.de(2027, 1),
        DiaDoMes.de(7));
  }

  @Test
  void cadaParcelaPagaJurosEAmortiza() {
    var cronograma = divida("1000.00", "10", "600.00").cronograma();

    assertThat(cronograma).hasSize(2);
    var primeira = cronograma.get(0);
    assertThat(primeira.juros()).isEqualTo(Money.de("100.00"));
    assertThat(primeira.amortizacao()).isEqualTo(Money.de("500.00"));
    assertThat(primeira.saldoApos()).isEqualTo(Money.de("500.00"));
    var ultima = cronograma.get(1);
    assertThat(ultima.valor()).isEqualTo(Money.de("550.00"));
    assertThat(ultima.saldoApos()).isEqualTo(Money.ZERO);
  }

  @Test
  void geraMovimentosAteQuitar() {
    var d = divida("1000.00", "10", "600.00");

    assertThat(d.movimentosEm(Competencia.de(2026, 12))).isEmpty();
    var m = d.movimentosEm(Competencia.de(2027, 1)).get(0);
    assertThat(m.descricao()).isEqualTo("Banco (1/2)");
    assertThat(m.chave()).isEqualTo("d1");
    assertThat(m.valorEmParcelas()).isEqualTo(Money.de("600.00"));
    assertThat(d.movimentosEm(Competencia.de(2027, 2)).get(0).valor())
        .isEqualTo(Money.de("550.00"));
    assertThat(d.movimentosEm(Competencia.de(2027, 3))).isEmpty();
    assertThat(d.quitadaEm()).isEqualTo(Competencia.de(2027, 2));
    assertThat(d.jurosTotais()).isEqualTo(Money.de("150.00"));
  }

  @Test
  void rejeitaParcelaQueNaoCobreOsJuros() {
    assertThatThrownBy(() -> divida("1000.00", "10", "100.00"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("juros");
  }

  @Test
  void rejeitaDividaQueNuncaQuita() {
    assertThatThrownBy(() -> divida("100000.00", "1", "1000.01"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejeitaValoresNaoPositivos() {
    assertThatThrownBy(() -> divida("0.00", "1", "100.00"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
