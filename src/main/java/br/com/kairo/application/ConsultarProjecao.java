package br.com.kairo.application;

import br.com.kairo.application.cadastro.DadosDoEspaco;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.shared.Competencia;
import java.time.Clock;

public class ConsultarProjecao {

  public static final int MESES_PADRAO = 13;
  public static final int MESES_MAXIMO = 60;

  private final DadosDoEspaco dados;
  private final MotorProjecao motor;
  private final Clock relogio;

  public ConsultarProjecao(DadosDoEspaco dados, MotorProjecao motor, Clock relogio) {
    this.dados = dados;
    this.motor = motor;
    this.relogio = relogio;
  }

  /** Projeta a partir do mês corrente. */
  public Projecao executar(String usuarioId, String espacoId, int meses) {
    if (meses < 1 || meses > MESES_MAXIMO) {
      throw new IllegalArgumentException("meses deve estar entre 1 e " + MESES_MAXIMO);
    }
    var inicio = Competencia.de(java.time.LocalDate.now(relogio));
    return motor.calcular(
        inicio, meses, dados.fontes(usuarioId, espacoId), ConfiguracaoSaude.padrao());
  }
}
