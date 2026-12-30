package br.com.kairo.domain.cartao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CartaoTest {

  // Fecha dia 25, vence dia 2 (vence no mês seguinte ao fechamento).
  private final Cartao nubank = new Cartao("c1", "Nubank", DiaDoMes.de(25), DiaDoMes.de(2), null);

  private static CompraParcelada compra(String id, String valor, int parcelas, String data) {
    return new CompraParcelada(
        id, "Compra " + id, Money.de(valor), parcelas, LocalDate.parse(data));
  }

  @Test
  void compraAteODiaDoFechamentoVenceNoMesSeguinte() {
    assertThat(nubank.competenciaDoVencimento(LocalDate.parse("2027-01-25")))
        .isEqualTo(Competencia.de(2027, 2));
  }

  @Test
  void compraDepoisDoFechamentoVaiParaAProximaFatura() {
    assertThat(nubank.competenciaDoVencimento(LocalDate.parse("2027-01-26")))
        .isEqualTo(Competencia.de(2027, 3));
  }

  @Test
  void vencimentoPosteriorAoFechamentoCaiNoMesmoMes() {
    var cartao = new Cartao("c2", "Itaú", DiaDoMes.de(5), DiaDoMes.de(15), null);
    assertThat(cartao.competenciaDoVencimento(LocalDate.parse("2027-01-05")))
        .isEqualTo(Competencia.de(2027, 1));
    assertThat(cartao.competenciaDoVencimento(LocalDate.parse("2027-01-06")))
        .isEqualTo(Competencia.de(2027, 2));
  }

  @Test
  void fechamentoDia31EmFevereiroUsaOUltimoDiaDoMes() {
    var cartao = new Cartao("c3", "Banco", DiaDoMes.de(31), DiaDoMes.de(10), null);
    assertThat(cartao.competenciaDoVencimento(LocalDate.parse("2027-02-28")))
        .isEqualTo(Competencia.de(2027, 3));
  }

  @Test
  void compraParceladaGeraUmaParcelaPorFaturaComChaveParaLiberacao() {
    var cartao = nubank.comCompra(compra("nb", "600.00", 3, "2027-01-10"));

    assertThat(cartao.movimentosEm(Competencia.de(2027, 1))).isEmpty();
    var fev = cartao.movimentosEm(Competencia.de(2027, 2));
    assertThat(fev).hasSize(1);
    var m = fev.get(0);
    assertThat(m.natureza()).isEqualTo(Natureza.FATURA);
    assertThat(m.chave()).isEqualTo("nb");
    assertThat(m.valor()).isEqualTo(Money.de("200.00"));
    assertThat(m.valorEmParcelas()).isEqualTo(Money.de("200.00"));
    assertThat(m.descricao()).isEqualTo("Nubank: Compra nb (1/3)");
    assertThat(m.dia()).isEqualTo(DiaDoMes.de(2));
    assertThat(cartao.movimentosEm(Competencia.de(2027, 4))).hasSize(1);
    assertThat(cartao.movimentosEm(Competencia.de(2027, 5))).isEmpty();
  }

  @Test
  void compraAVistaNaoContaComoParcela() {
    var cartao = nubank.comCompra(compra("av", "90.00", 1, "2027-01-10"));
    var m = cartao.movimentosEm(Competencia.de(2027, 2)).get(0);

    assertThat(m.chave()).isNull();
    assertThat(m.valorEmParcelas()).isEqualTo(Money.ZERO);
    assertThat(m.descricao()).isEqualTo("Nubank: Compra av");
  }

  @Test
  void centavosSobrantesNaoSeperdem() {
    var cartao = nubank.comCompra(compra("x", "100.00", 3, "2027-01-10"));
    var soma =
        Money.somaDe(
            Competencia.de(2027, 2).proximas(3).stream()
                .flatMap(c -> cartao.movimentosEm(c).stream())
                .map(m -> m.valor())
                .toList());

    assertThat(soma).isEqualTo(Money.de("100.00"));
  }

  @Test
  void rejeitaCompraInvalida() {
    assertThatThrownBy(() -> compra("a", "0.00", 1, "2027-01-10"))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> compra("a", "10.00", 0, "2027-01-10"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
