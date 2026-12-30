package br.com.kairo.domain.jornada;

import br.com.kairo.domain.projecao.MesProjetado;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.projecao.StatusMes;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Optional;

/**
 * Etapas: sair do vermelho (algum dos 3 primeiros meses vermelho), quitar dívidas (ainda há
 * parcelas), formar a reserva e investir. A meta da reserva é {@code mesesDeReserva} vezes a média
 * mensal de saídas sem parcelas nos 3 primeiros meses; a estimativa supõe que a sobra de cada mês
 * livre de parcelas vai para a reserva.
 */
public class CalculadoraJornada {

  private static final int MESES_DE_ANALISE = 3;

  public Jornada calcular(Projecao projecao, Money reservaAtual, int mesesDeReserva) {
    if (mesesDeReserva < 1) {
      throw new IllegalArgumentException("a reserva deve cobrir ao menos 1 mês");
    }
    List<MesProjetado> meses = projecao.meses();
    int primeiroLivre = primeiroMesSemParcelas(meses);
    Optional<Competencia> semDividas =
        primeiroLivre < 0 ? Optional.empty() : Optional.of(meses.get(primeiroLivre).competencia());

    Money meta = metaDaReserva(meses, mesesDeReserva);
    Optional<Competencia> estimativa = estimarReserva(meses, primeiroLivre, reservaAtual, meta);

    return new Jornada(
        etapa(meses, primeiroLivre, reservaAtual, meta),
        semDividas,
        reservaAtual,
        meta,
        estimativa);
  }

  private static EtapaJornada etapa(
      List<MesProjetado> meses, int primeiroLivre, Money reservaAtual, Money meta) {
    boolean noVermelho =
        meses.stream().limit(MESES_DE_ANALISE).anyMatch(m -> m.status() == StatusMes.VERMELHO);
    if (noVermelho) {
      return EtapaJornada.SAIR_DO_VERMELHO;
    }
    if (primeiroLivre != 0) {
      return EtapaJornada.QUITAR_DIVIDAS;
    }
    return reservaAtual.menorQue(meta) ? EtapaJornada.FORMAR_RESERVA : EtapaJornada.INVESTIR;
  }

  /** Índice do primeiro mês a partir do qual não há mais parcelas; -1 se vai além do horizonte. */
  private static int primeiroMesSemParcelas(List<MesProjetado> meses) {
    int ultimoComParcela = -1;
    for (int i = 0; i < meses.size(); i++) {
      if (meses.get(i).parcelas().ehPositivo()) {
        ultimoComParcela = i;
      }
    }
    return ultimoComParcela + 1 < meses.size() ? ultimoComParcela + 1 : -1;
  }

  private static Money metaDaReserva(List<MesProjetado> meses, int mesesDeReserva) {
    List<Money> custos =
        meses.stream().limit(MESES_DE_ANALISE).map(m -> m.saidas().subtrair(m.parcelas())).toList();
    return Money.mediaDe(custos).vezes(mesesDeReserva);
  }

  private static Optional<Competencia> estimarReserva(
      List<MesProjetado> meses, int primeiroLivre, Money reservaAtual, Money meta) {
    if (!reservaAtual.menorQue(meta)) {
      return Optional.of(meses.get(0).competencia());
    }
    if (primeiroLivre < 0) {
      return Optional.empty();
    }
    Money acumulado = reservaAtual;
    for (MesProjetado mes : meses.subList(primeiroLivre, meses.size())) {
      if (mes.saldo().ehPositivo()) {
        acumulado = acumulado.somar(mes.saldo());
      }
      if (!acumulado.menorQue(meta)) {
        return Optional.of(mes.competencia());
      }
    }
    return Optional.empty();
  }
}
