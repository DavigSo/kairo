package br.com.kairo.domain.projecao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MotorProjecaoTest {

  private static final Competencia DEZ_2026 = Competencia.de(2026, 12);
  private final MotorProjecao motor = new MotorProjecao(ClassificadorSaude.padrao());

  private static Money r(String v) {
    return Money.de(v);
  }

  private static FonteDeMovimentos receita(String valor) {
    return c -> List.of(Movimento.receita("Salário", r(valor), DiaDoMes.de(5)));
  }

  private static FonteDeMovimentos fixa(String valor) {
    return c ->
        List.of(
            Movimento.saida(Natureza.FIXA, null, "Aluguel", r(valor), Money.ZERO, DiaDoMes.de(10)));
  }

  /** Acordo com 'ate' parcelas a partir de DEZ_2026 (inclusive). */
  private static FonteDeMovimentos acordo(String nome, String valor, int parcelas) {
    return c ->
        DEZ_2026.mesesAte(c) < parcelas
            ? List.of(
                Movimento.saida(Natureza.ACORDO, nome, nome, r(valor), r(valor), DiaDoMes.de(10)))
            : List.of();
  }

  @Test
  void calculaSaldoEAcumuladoPorCompetencia() {
    var projecao =
        motor.calcular(
            DEZ_2026, 3, List.of(receita("5000"), fixa("3000")), ConfiguracaoSaude.padrao());

    assertThat(projecao.meses()).hasSize(3);
    var primeiro = projecao.meses().get(0);
    assertThat(primeiro.competencia()).isEqualTo(DEZ_2026);
    assertThat(primeiro.receitas()).isEqualTo(r("5000"));
    assertThat(primeiro.saidas()).isEqualTo(r("3000"));
    assertThat(primeiro.saldo()).isEqualTo(r("2000"));
    assertThat(projecao.meses().get(2).saldoAcumulado()).isEqualTo(r("6000"));
    assertThat(primeiro.saidasDe(Natureza.FIXA)).isEqualTo(r("3000"));
    assertThat(primeiro.saidasDe(Natureza.AVULSO)).isEqualTo(Money.ZERO);
  }

  @Test
  void calculaOsDoisComprometimentos() {
    var projecao =
        motor.calcular(
            DEZ_2026,
            1,
            List.of(receita("10000"), fixa("3000"), acordo("Rafha", "1000", 5)),
            ConfiguracaoSaude.padrao());

    var mes = projecao.meses().get(0);
    assertThat(mes.comprometimentoTotal().orElseThrow().valor()).isEqualByComparingTo("40.00");
    assertThat(mes.comprometimentoParcelas().orElseThrow().valor()).isEqualByComparingTo("10.00");
    assertThat(mes.parcelas()).isEqualTo(r("1000"));
    assertThat(mes.comprometimentoTotalAcimaDoLimite()).isFalse();
    assertThat(mes.status()).isEqualTo(StatusMes.VERDE);
  }

  @Test
  void sinalizaComprometimentoTotalAcimaDoLimiteSemMudarOStatus() {
    var mes =
        motor
            .calcular(
                DEZ_2026, 1, List.of(receita("10000"), fixa("8500")), ConfiguracaoSaude.padrao())
            .meses()
            .get(0);

    assertThat(mes.comprometimentoTotalAcimaDoLimite()).isTrue();
    assertThat(mes.status()).isEqualTo(StatusMes.VERDE);
  }

  @Test
  void statusPiorSeveridadeVence() {
    var config = ConfiguracaoSaude.padrao();
    // parcelas 35% -> amarelo
    assertThat(statusComParcelas("3500", config)).isEqualTo(StatusMes.AMARELO);
    // parcelas 60% -> vermelho
    assertThat(statusComParcelas("6000", config)).isEqualTo(StatusMes.VERMELHO);
    // parcelas 20% e meta de gasto ultrapassada -> amarelo
    var comMeta = config.comMetaDeGasto(r("1500"));
    assertThat(statusComParcelas("2000", comMeta)).isEqualTo(StatusMes.AMARELO);
  }

  private StatusMes statusComParcelas(String parcelas, ConfiguracaoSaude config) {
    return motor
        .calcular(DEZ_2026, 1, List.of(receita("10000"), acordo("X", parcelas, 3)), config)
        .meses()
        .get(0)
        .status();
  }

  @Test
  void saldoNegativoEVermelho() {
    var mes =
        motor
            .calcular(
                DEZ_2026, 1, List.of(receita("2000"), fixa("2500")), ConfiguracaoSaude.padrao())
            .meses()
            .get(0);
    assertThat(mes.saldo()).isEqualTo(r("-500"));
    assertThat(mes.status()).isEqualTo(StatusMes.VERMELHO);
  }

  @Test
  void mesSemRendaNaoQuebra() {
    var semDespesa =
        motor.calcular(DEZ_2026, 1, List.of(), ConfiguracaoSaude.padrao()).meses().get(0);
    assertThat(semDespesa.comprometimentoTotal()).isEmpty();
    assertThat(semDespesa.comprometimentoTotalAcimaDoLimite()).isFalse();
    assertThat(semDespesa.status()).isEqualTo(StatusMes.VERDE);

    var comParcela =
        motor
            .calcular(DEZ_2026, 1, List.of(acordo("X", "100", 2)), ConfiguracaoSaude.padrao())
            .meses()
            .get(0);
    assertThat(comParcela.comprometimentoParcelas()).isEmpty();
    assertThat(comParcela.comprometimentoTotalAcimaDoLimite()).isTrue();
    assertThat(comParcela.status()).isEqualTo(StatusMes.VERMELHO);
  }

  @Test
  void geraEventoDeLiberacaoQuandoCompromissosTerminam() {
    var projecao =
        motor.calcular(
            DEZ_2026,
            6,
            List.of(
                receita("10000"),
                acordo("Rafha", "400", 2),
                acordo("Noaldo", "300", 2),
                acordo("Marta", "200", 4)),
            ConfiguracaoSaude.padrao());

    assertThat(projecao.liberacoes()).hasSize(2);
    var primeiro = projecao.liberacoes().get(0);
    assertThat(primeiro.ultimoMes()).isEqualTo(Competencia.de(2027, 1));
    assertThat(primeiro.aPartirDe()).isEqualTo(Competencia.de(2027, 2));
    assertThat(primeiro.compromissos()).containsExactly("Rafha", "Noaldo");
    assertThat(primeiro.valorMensal()).isEqualTo(r("700"));
    assertThat(projecao.liberacoes().get(1).compromissos()).containsExactly("Marta");
  }

  @Test
  void semLiberacaoQuandoOCompromissoContinuaAteOFimDoHorizonte() {
    var projecao =
        motor.calcular(
            DEZ_2026,
            3,
            List.of(receita("10000"), acordo("Longo", "100", 12)),
            ConfiguracaoSaude.padrao());
    assertThat(projecao.liberacoes()).isEmpty();
  }

  @Test
  void rejeitaProjecaoSemMeses() {
    assertThatThrownBy(() -> motor.calcular(DEZ_2026, 0, List.of(), ConfiguracaoSaude.padrao()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void mantemMovimentosEImutabilidade() {
    var projecao = motor.calcular(DEZ_2026, 1, List.of(receita("100")), ConfiguracaoSaude.padrao());
    assertThat(projecao.meses().get(0).movimentos()).hasSize(1);
    var lista = new ArrayList<>(projecao.meses());
    assertThatThrownBy(() -> projecao.meses().add(lista.get(0)))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}
