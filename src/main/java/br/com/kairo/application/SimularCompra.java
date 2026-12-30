package br.com.kairo.application;

import br.com.kairo.application.cadastro.DadosDoEspaco;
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

  private final DadosDoEspaco dados;
  private final ConsultorCompra consultor;
  private final CalculadoraJornada calculadora;
  private final Clock relogio;

  public SimularCompra(
      DadosDoEspaco dados,
      ConsultorCompra consultor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    this.dados = dados;
    this.consultor = consultor;
    this.calculadora = calculadora;
    this.relogio = relogio;
  }

  public Competencia mesAtual() {
    return Competencia.de(LocalDate.now(relogio));
  }

  public Simulacao executar(String usuarioId, String espacoId, CompraSimulada compra) {
    var resultado =
        consultor.consultar(
            mesAtual(),
            ConsultarJornada.HORIZONTE_EM_MESES,
            dados.fontes(usuarioId, espacoId),
            ConfiguracaoSaude.padrao(),
            compra);
    var saldoReserva = dados.reserva(usuarioId, espacoId);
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
