package br.com.kairo.application;

import br.com.kairo.application.port.FontesDeMovimentosPort;
import br.com.kairo.application.port.ReservaPort;
import br.com.kairo.domain.consultor.CompraSimulada;
import br.com.kairo.domain.consultor.ConsultorCompra;
import br.com.kairo.domain.consultor.ResultadoConsulta;
import br.com.kairo.domain.jornada.CalculadoraJornada;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.shared.Competencia;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public class SimularCompra {

  /**
   * {@code adiamentoSemDividas}: meses a mais até ficar sem dívidas; vazio se não dá para medir.
   */
  public record Simulacao(ResultadoConsulta resultado, Optional<Integer> adiamentoSemDividas) {}

  private final FontesDeMovimentosPort fontes;
  private final ReservaPort reserva;
  private final ConsultorCompra consultor;
  private final CalculadoraJornada calculadora;
  private final Clock relogio;

  public SimularCompra(
      FontesDeMovimentosPort fontes,
      ReservaPort reserva,
      ConsultorCompra consultor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    this.fontes = fontes;
    this.reserva = reserva;
    this.consultor = consultor;
    this.calculadora = calculadora;
    this.relogio = relogio;
  }

  public Competencia mesAtual() {
    return Competencia.de(LocalDate.now(relogio));
  }

  public Simulacao executar(CompraSimulada compra) {
    var resultado =
        consultor.consultar(
            mesAtual(),
            ConsultarJornada.HORIZONTE_EM_MESES,
            fontes.carregar(),
            ConfiguracaoSaude.padrao(),
            compra);
    var saldoReserva = reserva.reservaAtual();
    var sem =
        calculadora.calcular(
            resultado.semCompra(), saldoReserva, ConsultarJornada.MESES_DE_RESERVA);
    var com =
        calculadora.calcular(
            resultado.comCompra(), saldoReserva, ConsultarJornada.MESES_DE_RESERVA);
    Optional<Integer> adiamento =
        sem.dataSemDividas()
            .flatMap(antes -> com.dataSemDividas().map(depois -> antes.mesesAte(depois)));
    return new Simulacao(resultado, adiamento);
  }
}
