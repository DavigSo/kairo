package br.com.kairo.domain.jornada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.acordo.AcordoParcelado;
import br.com.kairo.domain.despesa.DespesaFixa;
import br.com.kairo.domain.projecao.ClassificadorSaude;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.receita.PagamentoPrevisto;
import br.com.kairo.domain.receita.Receita;
import br.com.kairo.domain.receita.TipoReceita;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalculadoraJornadaTest {

  private static final Competencia JAN = Competencia.de(2027, 1);
  private static final List<MarcoDeReserva> TRES_SALARIOS =
      List.of(new MarcoDeReserva(Competencia.de(2027, 12), 3));
  private final CalculadoraJornada calculadora = new CalculadoraJornada();

  private static Projecao projetar(String despesa, AcordoParcelado... acordos) {
    List<FonteDeMovimentos> fontes = new ArrayList<>();
    fontes.add(
        Receita.mensal(
            "r",
            TipoReceita.SALARIO,
            "Salário",
            JAN,
            null,
            List.of(new PagamentoPrevisto(DiaDoMes.de(5), Money.de("5000.00")))));
    fontes.add(DespesaFixa.fixa("f", "Contas", DiaDoMes.de(10), Money.de(despesa), JAN));
    fontes.addAll(List.of(acordos));
    return new MotorProjecao(ClassificadorSaude.padrao())
        .calcular(JAN, 12, fontes, ConfiguracaoSaude.padrao());
  }

  private static AcordoParcelado acordo(int parcelas) {
    return new AcordoParcelado(
        "a", "Rafha", Money.de("1000.00"), parcelas, 0, JAN, DiaDoMes.de(15));
  }

  @Test
  void mesNegativoMantemNaEtapaDeSairDoVermelho() {
    var j = calculadora.calcular(projetar("6000.00"), Money.ZERO, TRES_SALARIOS);

    assertThat(j.etapa()).isEqualTo(EtapaJornada.SAIR_DO_VERMELHO);
  }

  @Test
  void comParcelasEmAbertoEstaQuitandoDividas() {
    var j = calculadora.calcular(projetar("2000.00", acordo(3)), Money.ZERO, TRES_SALARIOS);

    assertThat(j.etapa()).isEqualTo(EtapaJornada.QUITAR_DIVIDAS);
    assertThat(j.dataSemDividas()).contains(Competencia.de(2027, 4));
    assertThat(j.reservaMeta()).isEqualTo(Money.de("15000.00"));
    assertThat(j.reservaEstimativa()).contains(Competencia.de(2027, 8));
  }

  @Test
  void semDividasESemReservaEstaFormandoReserva() {
    var j = calculadora.calcular(projetar("2000.00"), Money.ZERO, TRES_SALARIOS);

    assertThat(j.etapa()).isEqualTo(EtapaJornada.FORMAR_RESERVA);
    assertThat(j.dataSemDividas()).contains(JAN);
    assertThat(j.reservaEstimativa()).contains(Competencia.de(2027, 5));
  }

  @Test
  void reservaNaMetaLiberaInvestir() {
    var j = calculadora.calcular(projetar("2000.00"), Money.de("15000.00"), TRES_SALARIOS);

    assertThat(j.etapa()).isEqualTo(EtapaJornada.INVESTIR);
    assertThat(j.reservaEstimativa()).contains(JAN);
  }

  @Test
  void dividaAlemDoHorizonteNaoTemDataNemEstimativa() {
    var j = calculadora.calcular(projetar("2000.00", acordo(20)), Money.ZERO, TRES_SALARIOS);

    assertThat(j.dataSemDividas()).isEmpty();
    assertThat(j.reservaEstimativa()).isEmpty();
    assertThat(j.etapa()).isEqualTo(EtapaJornada.QUITAR_DIVIDAS);
  }

  @Test
  void marcosEscalonadosSaoPerseguidosUmDeCadaVez() {
    var marcos =
        List.of(
            new MarcoDeReserva(Competencia.de(2027, 12), 3),
            new MarcoDeReserva(Competencia.de(2027, 6), 1));

    var j = calculadora.calcular(projetar("2000.00"), Money.de("6000.00"), marcos);

    assertThat(j.metas()).extracting(m -> m.marco().salarios()).containsExactly(1, 3);
    assertThat(j.metas()).extracting(MetaDeReserva::atingido).containsExactly(true, false);
    assertThat(j.reservaMeta()).isEqualTo(Money.de("15000.00"));
    assertThat(j.etapa()).isEqualTo(EtapaJornada.FORMAR_RESERVA);
    assertThat(j.reservaEstimativa()).contains(Competencia.de(2027, 3));
  }

  @Test
  void rejeitaReservaSemMarcos() {
    assertThatThrownBy(() -> calculadora.calcular(projetar("2000.00"), Money.ZERO, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void marcoExigeAoMenosUmSalario() {
    assertThatThrownBy(() -> new MarcoDeReserva(JAN, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
