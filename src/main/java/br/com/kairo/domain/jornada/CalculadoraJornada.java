package br.com.kairo.domain.jornada;

import br.com.kairo.domain.projecao.MesProjetado;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.projecao.StatusMes;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Etapas: sair do vermelho (algum dos 3 primeiros meses vermelho), quitar dívidas (ainda há
 * parcelas), formar a reserva e investir. Cada marco vale {@code salarios} vezes o salário mensal
 * (média das receitas dos 3 primeiros meses com receita); a estimativa supõe que a sobra de cada
 * mês livre de parcelas vai para a reserva.
 */
public class CalculadoraJornada {

  private static final int MESES_DE_ANALISE = 3;

  public Jornada calcular(
      Projecao projecao, Money reservaAtual, List<MarcoDeReserva> marcosInformados) {
    if (marcosInformados.isEmpty()) {
      throw new IllegalArgumentException("informe ao menos um marco de reserva");
    }
    List<MarcoDeReserva> marcos =
        marcosInformados.stream().sorted(Comparator.comparing(MarcoDeReserva::ate)).toList();
    List<MesProjetado> meses = projecao.meses();
    int primeiroLivre = primeiroMesSemParcelas(meses);
    Optional<Competencia> semDividas =
        primeiroLivre < 0 ? Optional.empty() : Optional.of(meses.get(primeiroLivre).competencia());

    Money salario = salarioMensal(meses);
    List<MetaDeReserva> metas =
        marcos.stream()
            .map(
                m -> {
                  Money valor = salario.vezes(m.salarios());
                  return new MetaDeReserva(m, valor, !reservaAtual.menorQue(valor));
                })
            .toList();
    MetaDeReserva atual =
        metas.stream().filter(m -> !m.atingido()).findFirst().orElse(metas.get(metas.size() - 1));
    Money meta = atual.valor();
    Optional<Competencia> estimativa = estimarReserva(meses, primeiroLivre, reservaAtual, meta);

    return new Jornada(
        etapa(meses, primeiroLivre, metas), semDividas, reservaAtual, meta, estimativa, metas);
  }

  private static EtapaJornada etapa(
      List<MesProjetado> meses, int primeiroLivre, List<MetaDeReserva> metas) {
    boolean noVermelho =
        meses.stream().limit(MESES_DE_ANALISE).anyMatch(m -> m.status() == StatusMes.VERMELHO);
    if (noVermelho) {
      return EtapaJornada.SAIR_DO_VERMELHO;
    }
    if (primeiroLivre != 0) {
      return EtapaJornada.QUITAR_DIVIDAS;
    }
    return metas.stream().allMatch(MetaDeReserva::atingido)
        ? EtapaJornada.INVESTIR
        : EtapaJornada.FORMAR_RESERVA;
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

  private static Money salarioMensal(List<MesProjetado> meses) {
    List<Money> rendas =
        meses.stream()
            .map(MesProjetado::receitas)
            .filter(Money::ehPositivo)
            .limit(MESES_DE_ANALISE)
            .toList();
    return rendas.isEmpty() ? Money.ZERO : Money.mediaDe(rendas);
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
