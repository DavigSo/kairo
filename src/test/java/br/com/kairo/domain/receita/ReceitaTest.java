package br.com.kairo.domain.receita;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReceitaTest {

  private static PagamentoPrevisto pag(int dia, String valor) {
    return new PagamentoPrevisto(DiaDoMes.de(dia), Money.de(valor));
  }

  private final Receita salario =
      Receita.mensal(
          "1",
          TipoReceita.SALARIO,
          "Salário",
          Competencia.de(2027, 1),
          Competencia.de(2027, 6),
          List.of(pag(15, "2000"), pag(30, "3000")));

  @Test
  void salarioDivididoGeraUmMovimentoPorPagamento() {
    List<Movimento> movimentos = salario.movimentosEm(Competencia.de(2027, 3));
    assertThat(movimentos)
        .extracting(Movimento::valor)
        .containsExactly(Money.de("2000"), Money.de("3000"));
    assertThat(movimentos).extracting(m -> m.dia().valor()).containsExactly(15, 30);
  }

  @Test
  void respeitaAVigenciaMensal() {
    assertThat(salario.movimentosEm(Competencia.de(2026, 12))).isEmpty();
    assertThat(salario.movimentosEm(Competencia.de(2027, 1))).hasSize(2);
    assertThat(salario.movimentosEm(Competencia.de(2027, 6))).hasSize(2);
    assertThat(salario.movimentosEm(Competencia.de(2027, 7))).isEmpty();
  }

  @Test
  void semFimContinuaIndefinidamente() {
    var semFim =
        Receita.mensal(
            "2",
            TipoReceita.OUTROS,
            "Aluguel recebido",
            Competencia.de(2027, 1),
            null,
            List.of(pag(5, "100")));
    assertThat(semFim.movimentosEm(Competencia.de(2035, 1))).hasSize(1);
  }

  @Test
  void receitaUnicaSoApareceNaCompetenciaDeInicio() {
    var plr =
        Receita.unica(
            "3", TipoReceita.PLR, "PLR", Competencia.de(2027, 3), List.of(pag(20, "4000")));
    assertThat(plr.movimentosEm(Competencia.de(2027, 2))).isEmpty();
    assertThat(plr.movimentosEm(Competencia.de(2027, 3))).hasSize(1);
    assertThat(plr.movimentosEm(Competencia.de(2027, 4))).isEmpty();
  }

  @Test
  void sobrescritaSubstituiOsRecebimentosDoMes() {
    var comDezembro = salario.comSobrescrita(Competencia.de(2027, 2), List.of(pag(15, "9000")));
    assertThat(comDezembro.movimentosEm(Competencia.de(2027, 2)))
        .extracting(Movimento::valor)
        .containsExactly(Money.de("9000"));
    assertThat(comDezembro.movimentosEm(Competencia.de(2027, 3))).hasSize(2);
    assertThat(salario.movimentosEm(Competencia.de(2027, 2))).hasSize(2);
  }

  @Test
  void validaDados() {
    assertThatThrownBy(
            () ->
                Receita.mensal(
                    "x", TipoReceita.SALARIO, "d", Competencia.de(2027, 1), null, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () ->
                Receita.mensal(
                    "x",
                    TipoReceita.SALARIO,
                    "d",
                    Competencia.de(2027, 5),
                    Competencia.de(2027, 4),
                    List.of(pag(1, "1"))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> pag(1, "-1")).isInstanceOf(IllegalArgumentException.class);
  }
}
