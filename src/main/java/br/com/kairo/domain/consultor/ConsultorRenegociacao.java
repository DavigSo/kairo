package br.com.kairo.domain.consultor;

import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.ArrayList;
import java.util.List;

/** Compara manter a dívida como está com trocá-la por uma renegociação. */
public class ConsultorRenegociacao {

  /** {@code economia} positiva: a proposta custa menos que o saldo atual. */
  public record Resultado(
      Money saldoAtual,
      Money totalProposta,
      Money economia,
      Money valorParcela,
      List<ImpactoNoMes> impactos,
      Projecao manter,
      Projecao renegociar) {

    public Resultado {
      impactos = List.copyOf(impactos);
    }
  }

  private final MotorProjecao motor;

  public ConsultorRenegociacao(MotorProjecao motor) {
    this.motor = motor;
  }

  /**
   * @param fontes todas as fontes do espaço, com a dívida como está
   * @param fontesSemDivida as mesmas fontes sem o plano atual da dívida
   */
  public Resultado consultar(
      Competencia inicio,
      int meses,
      List<? extends FonteDeMovimentos> fontes,
      List<? extends FonteDeMovimentos> fontesSemDivida,
      ConfiguracaoSaude configuracao,
      Renegociacao proposta) {
    var manter = motor.calcular(inicio, meses, fontes, configuracao);
    List<FonteDeMovimentos> comProposta = new ArrayList<>(fontesSemDivida);
    comProposta.add(proposta);
    var renegociar = motor.calcular(inicio, meses, comProposta, configuracao);

    List<ImpactoNoMes> impactos = new ArrayList<>();
    for (int i = 0; i < renegociar.meses().size(); i++) {
      var com = renegociar.meses().get(i);
      if (proposta.movimentosEm(com.competencia()).isEmpty()) {
        continue;
      }
      var sem = manter.meses().get(i);
      impactos.add(
          new ImpactoNoMes(
              com.competencia(),
              sem.status(),
              com.status(),
              sem.saldo(),
              com.saldo(),
              com.comprometimentoParcelas()));
    }
    return new Resultado(
        proposta.saldo(),
        proposta.totalPago(),
        proposta.economia(),
        proposta.valoresDasParcelas().get(0),
        impactos,
        manter,
        renegociar);
  }
}
