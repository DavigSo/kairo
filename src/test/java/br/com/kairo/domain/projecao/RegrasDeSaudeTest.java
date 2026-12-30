package br.com.kairo.domain.projecao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RegrasDeSaudeTest {

  private final ConfiguracaoSaude config = ConfiguracaoSaude.padrao();
  private final ClassificadorSaude classificador = ClassificadorSaude.padrao();

  private static IndicadoresMes indicadores(String parcelasPct, String saldo) {
    return new IndicadoresMes(
        Money.de("1000"),
        Money.de("500"),
        Money.de("100"),
        Money.de(saldo),
        Optional.of(Percentual.de(parcelasPct)));
  }

  @Test
  void limitesDeParcelasSaoInclusivosNoLadoSaudavel() {
    assertThat(classificador.classificar(indicadores("30.00", "10"), config))
        .isEqualTo(StatusMes.VERDE);
    assertThat(classificador.classificar(indicadores("30.01", "10"), config))
        .isEqualTo(StatusMes.AMARELO);
    assertThat(classificador.classificar(indicadores("50.00", "10"), config))
        .isEqualTo(StatusMes.AMARELO);
    assertThat(classificador.classificar(indicadores("50.01", "10"), config))
        .isEqualTo(StatusMes.VERMELHO);
  }

  @Test
  void saldoNegativoEVermelhoMesmoComParcelasBaixas() {
    assertThat(classificador.classificar(indicadores("5", "-0.01"), config))
        .isEqualTo(StatusMes.VERMELHO);
    assertThat(classificador.classificar(indicadores("5", "0"), config)).isEqualTo(StatusMes.VERDE);
  }

  @Test
  void metaDeGastoUltrapassadaEAmarelo() {
    var comMeta = config.comMetaDeGasto(Money.de("499.99"));
    assertThat(classificador.classificar(indicadores("5", "10"), comMeta))
        .isEqualTo(StatusMes.AMARELO);
    var naMeta = config.comMetaDeGasto(Money.de("500"));
    assertThat(classificador.classificar(indicadores("5", "10"), naMeta))
        .isEqualTo(StatusMes.VERDE);
  }

  @Test
  void regraNovaPodeSerAdicionadaSemMudarAsDemais() {
    var classificadorComRegra =
        new ClassificadorSaude(List.of((i, c) -> StatusMes.AMARELO, (i, c) -> StatusMes.VERDE));
    assertThat(classificadorComRegra.classificar(indicadores("5", "10"), config))
        .isEqualTo(StatusMes.AMARELO);
  }

  @Test
  void configuracaoValidaOsLimites() {
    assertThatThrownBy(
            () ->
                new ConfiguracaoSaude(
                    Percentual.de(60), Percentual.de(50), Percentual.de(80), Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(ConfiguracaoSaude.padrao().limiteComprometimentoTotal())
        .isEqualTo(Percentual.de(80));
  }

  @Test
  void movimentoValidaAsParcelas() {
    assertThatThrownBy(
            () ->
                Movimento.saida(
                    Natureza.ACORDO, "k", "d", Money.de("10"), Money.de("11"), DiaDoMes.de(1)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () ->
                Movimento.saida(
                    Natureza.RECEITA, null, "d", Money.de("10"), Money.ZERO, DiaDoMes.de(1)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(
            Movimento.saida(
                    Natureza.ACORDO, "k", "d", Money.de("10"), Money.de("10"), DiaDoMes.de(1))
                .ehCompromissoComFim())
        .isTrue();
    assertThat(Movimento.receita("d", Money.de("10"), DiaDoMes.de(1)).ehCompromissoComFim())
        .isFalse();
  }

  @Test
  void statusPiorEntreDois() {
    assertThat(StatusMes.pior(StatusMes.VERDE, StatusMes.AMARELO)).isEqualTo(StatusMes.AMARELO);
    assertThat(StatusMes.pior(StatusMes.VERMELHO, StatusMes.AMARELO)).isEqualTo(StatusMes.VERMELHO);
  }
}
