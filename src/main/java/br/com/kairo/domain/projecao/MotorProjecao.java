package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Projeta os próximos meses a partir de fontes de movimentos. Função pura: não guarda estado. */
public class MotorProjecao {

  private final ClassificadorSaude classificador;

  public MotorProjecao(ClassificadorSaude classificador) {
    this.classificador = classificador;
  }

  public Projecao calcular(
      Competencia inicio,
      int meses,
      List<? extends FonteDeMovimentos> fontes,
      ConfiguracaoSaude configuracao) {
    if (meses < 1) {
      throw new IllegalArgumentException("a projeção precisa de ao menos 1 mês");
    }
    List<MesProjetado> resultado = new ArrayList<>();
    Money acumulado = Money.ZERO;
    for (Competencia competencia : inicio.proximas(meses)) {
      List<Movimento> movimentos =
          fontes.stream().flatMap(f -> f.movimentosEm(competencia).stream()).toList();
      MesProjetado mes = montarMes(competencia, movimentos, acumulado, configuracao);
      acumulado = mes.saldoAcumulado();
      resultado.add(mes);
    }
    return new Projecao(resultado, detectarLiberacoes(resultado));
  }

  private MesProjetado montarMes(
      Competencia competencia,
      List<Movimento> movimentos,
      Money acumuladoAnterior,
      ConfiguracaoSaude configuracao) {
    Money receitas = somar(movimentos, true, Movimento::valor);
    Money saidas = somar(movimentos, false, Movimento::valor);
    Money parcelas = somar(movimentos, false, Movimento::valorEmParcelas);
    Money saldo = receitas.subtrair(saidas);

    Optional<Percentual> pesoParcelas = razao(parcelas, receitas);
    Optional<Percentual> pesoTotal = razao(saidas, receitas);
    boolean totalAcimaDoLimite =
        pesoTotal
            .map(p -> p.maiorQue(configuracao.limiteComprometimentoTotal()))
            .orElse(saidas.ehPositivo());

    var indicadores = new IndicadoresMes(receitas, saidas, parcelas, saldo, pesoParcelas);
    return new MesProjetado(
        competencia,
        receitas,
        saidas,
        parcelas,
        saidasPorNatureza(movimentos),
        saldo,
        acumuladoAnterior.somar(saldo),
        pesoTotal,
        pesoParcelas,
        totalAcimaDoLimite,
        classificador.classificar(indicadores, configuracao),
        movimentos);
  }

  private static Money somar(
      List<Movimento> movimentos, boolean entradas, Function<Movimento, Money> campo) {
    return Money.somaDe(
        movimentos.stream().filter(m -> m.natureza().ehEntrada() == entradas).map(campo).toList());
  }

  private static Map<Natureza, Money> saidasPorNatureza(List<Movimento> movimentos) {
    Map<Natureza, Money> porNatureza = new EnumMap<>(Natureza.class);
    for (Movimento m : movimentos) {
      if (!m.natureza().ehEntrada()) {
        porNatureza.merge(m.natureza(), m.valor(), Money::somar);
      }
    }
    return porNatureza;
  }

  private static Optional<Percentual> razao(Money parte, Money renda) {
    if (!renda.ehPositivo()) {
      return Optional.empty();
    }
    return Optional.of(parte.ehNegativo() ? Percentual.ZERO : Percentual.razao(parte, renda));
  }

  private static List<EventoLiberacao> detectarLiberacoes(List<MesProjetado> meses) {
    List<EventoLiberacao> eventos = new ArrayList<>();
    for (int i = 0; i < meses.size() - 1; i++) {
      MesProjetado atual = meses.get(i);
      MesProjetado proximo = meses.get(i + 1);
      Set<String> chavesDoProximo =
          proximo.movimentos().stream()
              .filter(Movimento::ehCompromissoComFim)
              .map(Movimento::chave)
              .collect(Collectors.toSet());
      List<Movimento> terminados =
          atual.movimentos().stream()
              .filter(Movimento::ehCompromissoComFim)
              .filter(m -> !chavesDoProximo.contains(m.chave()))
              .toList();
      if (!terminados.isEmpty()) {
        eventos.add(
            new EventoLiberacao(
                atual.competencia(),
                proximo.competencia(),
                terminados.stream().map(Movimento::descricao).toList(),
                Money.somaDe(terminados.stream().map(Movimento::valor).toList())));
      }
    }
    return eventos;
  }
}
