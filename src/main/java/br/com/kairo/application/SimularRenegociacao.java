package br.com.kairo.application;

import br.com.kairo.application.cadastro.DadosDoEspaco;
import br.com.kairo.domain.consultor.ConsultorRenegociacao;
import br.com.kairo.domain.consultor.Renegociacao;
import br.com.kairo.domain.jornada.CalculadoraJornada;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public class SimularRenegociacao {

  /** Proposta do credor; {@code mes} nulo significa o mês atual. */
  public record Proposta(
      BigDecimal desconto,
      BigDecimal entrada,
      int parcelas,
      BigDecimal taxaMensal,
      Competencia mes) {}

  /**
   * {@code mudancaSemDividas}: meses de diferença na data de ficar sem dívidas (positivo adia);
   * vazio se não dá para medir.
   */
  public record Simulacao(
      ConsultorRenegociacao.Resultado resultado, Optional<Integer> mudancaSemDividas) {}

  private final DadosDoEspaco dados;
  private final ConsultorRenegociacao consultor;
  private final CalculadoraJornada calculadora;
  private final Clock relogio;

  public SimularRenegociacao(
      DadosDoEspaco dados,
      ConsultorRenegociacao consultor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    this.dados = dados;
    this.consultor = consultor;
    this.calculadora = calculadora;
    this.relogio = relogio;
  }

  public Simulacao executar(String usuarioId, String espacoId, String dividaId, Proposta p) {
    var divida = dados.divida(usuarioId, espacoId, dividaId);
    var mesAtual = Competencia.de(LocalDate.now(relogio));
    var proposta =
        new Renegociacao(
            divida.nome(),
            Money.de(divida.saldo()),
            percentual(p.desconto()),
            p.entrada() == null ? Money.ZERO : Money.de(p.entrada()),
            p.parcelas(),
            percentual(p.taxaMensal()),
            p.mes() == null ? mesAtual : p.mes(),
            DiaDoMes.de(1));
    var resultado =
        consultor.consultar(
            mesAtual,
            ConsultarJornada.HORIZONTE_EM_MESES,
            dados.fontes(usuarioId, espacoId),
            dados.fontesSem(usuarioId, espacoId, dividaId),
            ConfiguracaoSaude.padrao(),
            proposta);
    var reserva = dados.reserva(usuarioId, espacoId);
    var marcos = ConsultarJornada.marcosPadrao(mesAtual);
    var antes = calculadora.calcular(resultado.manter(), reserva, marcos);
    var depois = calculadora.calcular(resultado.renegociar(), reserva, marcos);
    Optional<Integer> mudanca =
        antes.dataSemDividas().flatMap(a -> depois.dataSemDividas().map(d -> a.mesesAte(d)));
    return new Simulacao(resultado, mudanca);
  }

  private static Percentual percentual(BigDecimal valor) {
    return valor == null ? Percentual.ZERO : new Percentual(valor);
  }
}
