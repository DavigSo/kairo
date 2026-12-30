package br.com.kairo.domain.projecao;

import java.util.List;

public class ClassificadorSaude {

  private final List<RegraDeSaude> regras;

  public ClassificadorSaude(List<RegraDeSaude> regras) {
    this.regras = List.copyOf(regras);
  }

  /** Regras da Fase 1: saldo negativo, peso das parcelas e meta de gasto. */
  public static ClassificadorSaude padrao() {
    return new ClassificadorSaude(
        List.of(
            RegrasDeSaude::saldoNegativo,
            RegrasDeSaude::pesoDasParcelas,
            RegrasDeSaude::metaDeGastoUltrapassada));
  }

  public StatusMes classificar(IndicadoresMes indicadores, ConfiguracaoSaude configuracao) {
    StatusMes status = StatusMes.VERDE;
    for (RegraDeSaude regra : regras) {
      status = StatusMes.pior(status, regra.avaliar(indicadores, configuracao));
    }
    return status;
  }
}
