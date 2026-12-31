package br.com.kairo.application;

import br.com.kairo.application.cadastro.DadosDoEspaco;
import br.com.kairo.domain.jornada.CalculadoraJornada;
import br.com.kairo.domain.jornada.Jornada;
import br.com.kairo.domain.jornada.MarcoDeReserva;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.shared.Competencia;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class ConsultarJornada {

  static final int HORIZONTE_EM_MESES = 60;
  static final int SALARIOS_PADRAO = 3;

  private final DadosDoEspaco dados;
  private final MotorProjecao motor;
  private final CalculadoraJornada calculadora;
  private final Clock relogio;

  public ConsultarJornada(
      DadosDoEspaco dados, MotorProjecao motor, CalculadoraJornada calculadora, Clock relogio) {
    this.dados = dados;
    this.motor = motor;
    this.calculadora = calculadora;
    this.relogio = relogio;
  }

  public Jornada executar(String usuarioId, String espacoId) {
    var projecao =
        motor.calcular(
            Competencia.de(LocalDate.now(relogio)),
            HORIZONTE_EM_MESES,
            dados.fontes(usuarioId, espacoId),
            ConfiguracaoSaude.padrao());
    var configurados = dados.marcos(usuarioId, espacoId);
    var marcos =
        configurados.isEmpty()
            ? marcosPadrao(Competencia.de(LocalDate.now(relogio)))
            : configurados;
    return calculadora.calcular(projecao, dados.reserva(usuarioId, espacoId), marcos);
  }

  static List<MarcoDeReserva> marcosPadrao(Competencia hoje) {
    return List.of(new MarcoDeReserva(hoje.mais(HORIZONTE_EM_MESES), SALARIOS_PADRAO));
  }
}
