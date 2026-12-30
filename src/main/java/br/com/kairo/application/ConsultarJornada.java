package br.com.kairo.application;

import br.com.kairo.application.port.FontesDeMovimentosPort;
import br.com.kairo.application.port.ReservaPort;
import br.com.kairo.domain.jornada.CalculadoraJornada;
import br.com.kairo.domain.jornada.Jornada;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.shared.Competencia;
import java.time.Clock;
import java.time.LocalDate;

public class ConsultarJornada {

  static final int HORIZONTE_EM_MESES = 60;
  static final int MESES_DE_RESERVA = 3;

  private final FontesDeMovimentosPort fontes;
  private final ReservaPort reserva;
  private final MotorProjecao motor;
  private final CalculadoraJornada calculadora;
  private final Clock relogio;

  public ConsultarJornada(
      FontesDeMovimentosPort fontes,
      ReservaPort reserva,
      MotorProjecao motor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    this.fontes = fontes;
    this.reserva = reserva;
    this.motor = motor;
    this.calculadora = calculadora;
    this.relogio = relogio;
  }

  public Jornada executar() {
    var projecao =
        motor.calcular(
            Competencia.de(LocalDate.now(relogio)),
            HORIZONTE_EM_MESES,
            fontes.carregar(),
            ConfiguracaoSaude.padrao());
    return calculadora.calcular(projecao, reserva.reservaAtual(), MESES_DE_RESERVA);
  }
}
