package br.com.kairo.domain.despesa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DespesaFixaTest {

  private static final Competencia JAN = Competencia.de(2027, 1);

  private static Money r(String v) {
    return Money.de(v);
  }

  @Test
  void despesaFixaUsaOValorPadrao() {
    var aluguel = DespesaFixa.fixa("1", "Aluguel", DiaDoMes.de(15), r("1800"), JAN);
    var movimentos = aluguel.movimentosEm(Competencia.de(2027, 5));
    assertThat(movimentos).extracting(Movimento::valor).containsExactly(r("1800"));
    assertThat(movimentos.get(0).dia()).isEqualTo(DiaDoMes.de(15));
  }

  @Test
  void naoApareceForaDaVigencia() {
    var aluguel = DespesaFixa.fixa("1", "Aluguel", DiaDoMes.de(15), r("1800"), JAN);
    assertThat(aluguel.movimentosEm(Competencia.de(2026, 12))).isEmpty();

    var encerrada =
        new DespesaFixa(
            "2",
            "Curso",
            DiaDoMes.de(1),
            TipoValor.FIXO,
            r("100"),
            JAN,
            Competencia.de(2027, 3),
            Map.of(),
            List.of());
    assertThat(encerrada.movimentosEm(Competencia.de(2027, 3))).hasSize(1);
    assertThat(encerrada.movimentosEm(Competencia.de(2027, 4))).isEmpty();
  }

  @Test
  void valorInformadoDoMesTemPrioridade() {
    var energia =
        DespesaFixa.variavel(
            "3",
            "Energia",
            DiaDoMes.de(10),
            r("200"),
            JAN,
            Map.of(Competencia.de(2027, 4), r("350")));
    assertThat(energia.valorEm(Competencia.de(2027, 4))).isEqualTo(r("350"));
  }

  @Test
  void variavelSemValorUsaMediaDosUltimos3Informados() {
    var informados =
        Map.of(
            Competencia.de(2027, 1), r("100"),
            Competencia.de(2027, 2), r("200"),
            Competencia.de(2027, 3), r("300"),
            Competencia.de(2027, 4), r("400"));
    var energia = DespesaFixa.variavel("3", "Energia", DiaDoMes.de(10), r("50"), JAN, informados);

    // fev, mar e abr -> (200 + 300 + 400) / 3
    assertThat(energia.valorEm(Competencia.de(2027, 5))).isEqualTo(r("300"));
    // com menos de 3 meses informados, usa a média dos que existem
    var poucos =
        DespesaFixa.variavel(
            "6",
            "Energia",
            DiaDoMes.de(10),
            r("50"),
            JAN,
            Map.of(JAN, r("100"), Competencia.de(2027, 2), r("200")));
    assertThat(poucos.valorEm(Competencia.de(2027, 3))).isEqualTo(r("150"));
  }

  @Test
  void variavelSemHistoricoUsaPadraoOuZero() {
    var comPadrao = DespesaFixa.variavel("4", "Gás", DiaDoMes.de(5), r("80"), JAN, Map.of());
    assertThat(comPadrao.valorEm(JAN)).isEqualTo(r("80"));

    var semNada = DespesaFixa.variavel("5", "Água", DiaDoMes.de(5), null, JAN, Map.of());
    assertThat(semNada.valorEm(JAN)).isEqualTo(Money.ZERO);
    assertThat(semNada.movimentosEm(JAN)).isEmpty();
  }

  @Test
  void ajusteEntraComoMovimentoSeparadoComObservacao() {
    var energia =
        DespesaFixa.variavel("3", "Energia", DiaDoMes.de(10), r("200"), JAN, Map.of())
            .comAjuste(
                new AjusteDespesa(Competencia.de(2027, 2), r("66.26"), " referente a dezembro "));

    var fevereiro = energia.movimentosEm(Competencia.de(2027, 2));
    assertThat(fevereiro).extracting(Movimento::valor).containsExactly(r("200"), r("66.26"));
    assertThat(fevereiro.get(1).descricao()).isEqualTo("Energia: referente a dezembro");
    assertThat(energia.movimentosEm(JAN)).hasSize(1);
  }

  @Test
  void ajusteSemObservacaoUsaONome() {
    var aluguel =
        DespesaFixa.fixa("1", "Aluguel", DiaDoMes.de(15), r("1800"), JAN)
            .comAjuste(new AjusteDespesa(JAN, r("10"), null));
    assertThat(aluguel.movimentosEm(JAN).get(1).descricao()).isEqualTo("Aluguel");
  }

  @Test
  void estimadorSemHistoricoAnteriorNaoEstima() {
    assertThat(EstimadorMedia3Meses.estimar(Map.of(JAN, r("100")), JAN)).isEmpty();
    assertThat(EstimadorMedia3Meses.estimar(Map.of(), JAN)).isEmpty();
  }

  @Test
  void validaDados() {
    assertThatThrownBy(
            () ->
                new DespesaFixa(
                    "x",
                    "d",
                    DiaDoMes.de(1),
                    TipoValor.FIXO,
                    r("1"),
                    JAN,
                    Competencia.de(2026, 1),
                    null,
                    null))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
