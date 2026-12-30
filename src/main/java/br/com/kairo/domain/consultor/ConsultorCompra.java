package br.com.kairo.domain.consultor;

import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.MesProjetado;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.StatusMes;
import br.com.kairo.domain.shared.Competencia;
import java.util.ArrayList;
import java.util.List;

/** "Posso comprar?": o veredito vem do pior status entre os meses em que a compra pesa. */
public class ConsultorCompra {

  private final MotorProjecao motor;

  public ConsultorCompra(MotorProjecao motor) {
    this.motor = motor;
  }

  public ResultadoConsulta consultar(
      Competencia inicio,
      int meses,
      List<? extends FonteDeMovimentos> fontes,
      ConfiguracaoSaude configuracao,
      CompraSimulada compra) {
    var semCompra = motor.calcular(inicio, meses, fontes, configuracao);
    List<FonteDeMovimentos> comFontes = new ArrayList<>(fontes);
    comFontes.add(compra);
    var comCompra = motor.calcular(inicio, meses, comFontes, configuracao);

    List<ImpactoNoMes> impactos = new ArrayList<>();
    StatusMes pior = StatusMes.VERDE;
    for (int i = 0; i < comCompra.meses().size(); i++) {
      MesProjetado com = comCompra.meses().get(i);
      if (compra.movimentosEm(com.competencia()).isEmpty()) {
        continue;
      }
      MesProjetado sem = semCompra.meses().get(i);
      pior = StatusMes.pior(pior, com.status());
      impactos.add(
          new ImpactoNoMes(
              com.competencia(),
              sem.status(),
              com.status(),
              sem.saldo(),
              com.saldo(),
              com.comprometimentoParcelas()));
    }
    return new ResultadoConsulta(
        veredito(pior), impactos, compra.totalPago(), compra.jurosTotais(), semCompra, comCompra);
  }

  private static Veredito veredito(StatusMes pior) {
    return switch (pior) {
      case VERDE -> Veredito.CABE_BEM;
      case AMARELO -> Veredito.CABE_MAS_APERTA;
      case VERMELHO -> Veredito.MELHOR_ESPERAR;
    };
  }
}
