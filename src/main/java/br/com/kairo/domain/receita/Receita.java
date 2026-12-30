package br.com.kairo.domain.receita;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.shared.Competencia;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Receita mensal (com vigência) ou única. Uma sobrescrita substitui TODOS os recebimentos de uma
 * competência (ex.: dezembro com VR, PLR e 13º diferentes).
 */
public record Receita(
    String id,
    TipoReceita tipo,
    String descricao,
    Recorrencia recorrencia,
    Competencia inicio,
    Competencia fim,
    List<PagamentoPrevisto> pagamentos,
    Map<Competencia, List<PagamentoPrevisto>> sobrescritas)
    implements FonteDeMovimentos {

  public Receita {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(tipo, "tipo é obrigatório");
    Objects.requireNonNull(descricao, "descrição é obrigatória");
    Objects.requireNonNull(recorrencia, "recorrência é obrigatória");
    Objects.requireNonNull(inicio, "início é obrigatório");
    Objects.requireNonNull(pagamentos, "pagamentos são obrigatórios");
    if (pagamentos.isEmpty()) {
      throw new IllegalArgumentException("a receita precisa de ao menos um recebimento");
    }
    if (fim != null && fim.antesDe(inicio)) {
      throw new IllegalArgumentException("o fim da vigência não pode ser anterior ao início");
    }
    pagamentos = List.copyOf(pagamentos);
    sobrescritas = Map.copyOf(sobrescritas == null ? Map.of() : sobrescritas);
  }

  /** Mensal a partir de {@code inicio}; {@code fim} nulo significa sem data de término. */
  public static Receita mensal(
      String id,
      TipoReceita tipo,
      String descricao,
      Competencia inicio,
      Competencia fim,
      List<PagamentoPrevisto> pagamentos) {
    return new Receita(id, tipo, descricao, Recorrencia.MENSAL, inicio, fim, pagamentos, Map.of());
  }

  public static Receita unica(
      String id,
      TipoReceita tipo,
      String descricao,
      Competencia competencia,
      List<PagamentoPrevisto> pagamentos) {
    return new Receita(
        id, tipo, descricao, Recorrencia.UNICA, competencia, null, pagamentos, Map.of());
  }

  public Receita comSobrescrita(Competencia competencia, List<PagamentoPrevisto> novos) {
    Map<Competencia, List<PagamentoPrevisto>> mapa = new HashMap<>(sobrescritas);
    mapa.put(competencia, List.copyOf(novos));
    return new Receita(id, tipo, descricao, recorrencia, inicio, fim, pagamentos, mapa);
  }

  public boolean vigenteEm(Competencia competencia) {
    if (recorrencia == Recorrencia.UNICA) {
      return competencia.equals(inicio);
    }
    return !competencia.antesDe(inicio) && (fim == null || !competencia.depoisDe(fim));
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    if (!vigenteEm(competencia)) {
      return List.of();
    }
    return sobrescritas.getOrDefault(competencia, pagamentos).stream()
        .map(p -> Movimento.receita(descricao, p.valor(), p.dia()))
        .toList();
  }
}
