package br.com.kairo.domain.consultor;

import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.shared.Money;
import java.util.List;

public record ResultadoConsulta(
    Veredito veredito,
    List<ImpactoNoMes> impactos,
    Money totalPago,
    Money jurosTotais,
    Projecao semCompra,
    Projecao comCompra) {

  public ResultadoConsulta {
    impactos = List.copyOf(impactos);
  }
}
