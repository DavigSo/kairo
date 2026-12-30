package br.com.kairo.domain.despesa;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Valor do mês: o informado; senão, se variável, a média dos últimos 3 informados; senão o valor
 * padrão; senão zero. Ajustes entram como movimentos separados.
 */
public record DespesaFixa(
    String id,
    String nome,
    DiaDoMes vencimento,
    TipoValor tipoValor,
    Money valorPadrao,
    Competencia inicio,
    Competencia fim,
    Map<Competencia, Money> valoresInformados,
    List<AjusteDespesa> ajustes)
    implements FonteDeMovimentos {

  public DespesaFixa {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(nome, "nome é obrigatório");
    Objects.requireNonNull(vencimento, "vencimento é obrigatório");
    Objects.requireNonNull(tipoValor, "tipo de valor é obrigatório");
    Objects.requireNonNull(inicio, "início é obrigatório");
    if (fim != null && fim.antesDe(inicio)) {
      throw new IllegalArgumentException("o fim da vigência não pode ser anterior ao início");
    }
    valoresInformados = Map.copyOf(valoresInformados == null ? Map.of() : valoresInformados);
    ajustes = List.copyOf(ajustes == null ? List.of() : ajustes);
  }

  public static DespesaFixa fixa(
      String id, String nome, DiaDoMes vencimento, Money valor, Competencia inicio) {
    return new DespesaFixa(
        id, nome, vencimento, TipoValor.FIXO, valor, inicio, null, Map.of(), List.of());
  }

  public static DespesaFixa variavel(
      String id,
      String nome,
      DiaDoMes vencimento,
      Money valorPadrao,
      Competencia inicio,
      Map<Competencia, Money> valoresInformados) {
    return new DespesaFixa(
        id,
        nome,
        vencimento,
        TipoValor.VARIAVEL,
        valorPadrao,
        inicio,
        null,
        valoresInformados,
        List.of());
  }

  public DespesaFixa comAjuste(AjusteDespesa ajuste) {
    List<AjusteDespesa> novos = new ArrayList<>(ajustes);
    novos.add(ajuste);
    return new DespesaFixa(
        id, nome, vencimento, tipoValor, valorPadrao, inicio, fim, valoresInformados, novos);
  }

  public boolean vigenteEm(Competencia competencia) {
    return !competencia.antesDe(inicio) && (fim == null || !competencia.depoisDe(fim));
  }

  public Money valorEm(Competencia competencia) {
    Money informado = valoresInformados.get(competencia);
    if (informado != null) {
      return informado;
    }
    if (tipoValor == TipoValor.VARIAVEL) {
      var estimado = EstimadorMedia3Meses.estimar(valoresInformados, competencia);
      if (estimado.isPresent()) {
        return estimado.get();
      }
    }
    return valorPadrao != null ? valorPadrao : Money.ZERO;
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    if (!vigenteEm(competencia)) {
      return List.of();
    }
    List<Movimento> movimentos = new ArrayList<>();
    Money valor = valorEm(competencia);
    if (!valor.ehZero()) {
      movimentos.add(movimentoDeSaida(nome, valor));
    }
    for (AjusteDespesa ajuste : ajustes) {
      if (ajuste.competencia().equals(competencia)) {
        String descricao = ajuste.observacao().isEmpty() ? nome : nome + ": " + ajuste.observacao();
        movimentos.add(movimentoDeSaida(descricao, ajuste.valor()));
      }
    }
    return movimentos;
  }

  private Movimento movimentoDeSaida(String descricao, Money valor) {
    return Movimento.saida(Natureza.FIXA, null, descricao, valor, Money.ZERO, vencimento);
  }
}
