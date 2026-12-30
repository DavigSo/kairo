package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Percentual;

/** Regras de saúde da Fase 1. */
final class RegrasDeSaude {

  private RegrasDeSaude() {}

  static StatusMes saldoNegativo(IndicadoresMes i, ConfiguracaoSaude c) {
    return i.saldo().ehNegativo() ? StatusMes.VERMELHO : StatusMes.VERDE;
  }

  static StatusMes pesoDasParcelas(IndicadoresMes i, ConfiguracaoSaude c) {
    if (i.comprometimentoParcelas().isEmpty()) {
      return i.parcelas().ehPositivo() ? StatusMes.VERMELHO : StatusMes.VERDE;
    }
    Percentual peso = i.comprometimentoParcelas().get();
    if (peso.maiorQue(c.limiteParcelasCritico())) {
      return StatusMes.VERMELHO;
    }
    return peso.maiorQue(c.limiteParcelasAlerta()) ? StatusMes.AMARELO : StatusMes.VERDE;
  }

  static StatusMes metaDeGastoUltrapassada(IndicadoresMes i, ConfiguracaoSaude c) {
    return c.metaGastoMensal().filter(meta -> i.saidas().maiorQue(meta)).isPresent()
        ? StatusMes.AMARELO
        : StatusMes.VERDE;
  }
}
