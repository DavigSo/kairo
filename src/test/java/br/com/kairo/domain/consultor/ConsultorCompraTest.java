package br.com.kairo.domain.consultor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.despesa.DespesaFixa;
import br.com.kairo.domain.projecao.ClassificadorSaude;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.projecao.StatusMes;
import br.com.kairo.domain.receita.PagamentoPrevisto;
import br.com.kairo.domain.receita.Receita;
import br.com.kairo.domain.receita.TipoReceita;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConsultorCompraTest {

  private static final Competencia JAN = Competencia.de(2027, 1);

  // Renda 5.000 e contas 2.000: sobram 3.000 por mês, tudo verde.
  private final List<FonteDeMovimentos> base =
      List.of(
          Receita.mensal(
              "r",
              TipoReceita.SALARIO,
              "Salário",
              JAN,
              null,
              List.of(new PagamentoPrevisto(DiaDoMes.de(5), Money.de("5000.00")))),
          DespesaFixa.fixa("f", "Contas", DiaDoMes.de(10), Money.de("2000.00"), JAN));

  private final ConsultorCompra consultor =
      new ConsultorCompra(new MotorProjecao(ClassificadorSaude.padrao()));

  private static CompraSimulada compra(String valor, int parcelas, String taxa) {
    return new CompraSimulada(
        "TV", Money.de(valor), parcelas, Percentual.de(taxa), JAN, DiaDoMes.de(20));
  }

  private ResultadoConsulta consultar(CompraSimulada compra) {
    return consultor.consultar(JAN, 6, base, ConfiguracaoSaude.padrao(), compra);
  }

  @Test
  void compraPequenaCabeBem() {
    var r = consultar(compra("500.00", 1, "0"));

    assertThat(r.veredito()).isEqualTo(Veredito.CABE_BEM);
    assertThat(r.impactos()).hasSize(1);
    assertThat(r.impactos().get(0).saldoSem()).isEqualTo(Money.de("3000.00"));
    assertThat(r.impactos().get(0).saldoCom()).isEqualTo(Money.de("2500.00"));
  }

  @Test
  void parcelasPesadasApertam() {
    var r = consultar(compra("3600.00", 2, "0"));

    assertThat(r.veredito()).isEqualTo(Veredito.CABE_MAS_APERTA);
    assertThat(r.impactos()).hasSize(2);
    assertThat(r.impactos().get(0).statusSem()).isEqualTo(StatusMes.VERDE);
    assertThat(r.impactos().get(0).statusCom()).isEqualTo(StatusMes.AMARELO);
    assertThat(r.impactos().get(0).comprometimentoParcelasCom()).isPresent();
  }

  @Test
  void deixarOMesNegativoRecomendaEsperar() {
    var r = consultar(compra("4000.00", 1, "0"));

    assertThat(r.veredito()).isEqualTo(Veredito.MELHOR_ESPERAR);
  }

  @Test
  void jurosEncarecemACompraParcelada() {
    var compra = compra("1000.00", 4, "2");

    assertThat(compra.totalPago()).isGreaterThan(Money.de("1000.00"));
    assertThat(compra.jurosTotais()).isEqualTo(compra.totalPago().subtrair(Money.de("1000.00")));
    assertThat(consultar(compra).jurosTotais()).isEqualTo(compra.jurosTotais());
  }

  @Test
  void semJurosAsParcelasSomamOValor() {
    var compra = compra("100.00", 3, "0");

    assertThat(compra.totalPago()).isEqualTo(Money.de("100.00"));
    assertThat(compra.valoresDasParcelas()).hasSize(3);
  }

  @Test
  void movimentosDescrevemAVistaEParcelado() {
    var aVista = compra("100.00", 1, "0").movimentosEm(JAN).get(0);
    var parcelada = compra("100.00", 2, "0").movimentosEm(JAN.proxima()).get(0);

    assertThat(aVista.natureza()).isEqualTo(Natureza.AVULSO);
    assertThat(aVista.descricao()).isEqualTo("Simulação: TV");
    assertThat(parcelada.descricao()).isEqualTo("Simulação: TV (2/2)");
    assertThat(compra("100.00", 2, "0").movimentosEm(JAN.mais(2))).isEmpty();
    assertThat(compra("100.00", 2, "0").movimentosEm(JAN.anterior())).isEmpty();
  }

  @Test
  void rejeitaCompraInvalida() {
    assertThatThrownBy(() -> compra("0.00", 1, "0")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> compra("10.00", 0, "0")).isInstanceOf(IllegalArgumentException.class);
  }
}
