package br.com.kairo.adapters.in.web;

import br.com.kairo.domain.projecao.EventoLiberacao;
import br.com.kairo.domain.projecao.MesProjetado;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Projecao;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Percentuais em escala 0–100; nulos quando o mês não tem renda. */
public record ProjecaoResponse(List<MesResponse> meses, List<LiberacaoResponse> liberacoes) {

  public record MesResponse(
      String competencia,
      BigDecimal receitas,
      BigDecimal saidas,
      BigDecimal parcelas,
      BigDecimal saldo,
      BigDecimal saldoAcumulado,
      BigDecimal comprometimentoTotal,
      BigDecimal comprometimentoParcelas,
      boolean comprometimentoTotalAcimaDoLimite,
      String status,
      List<MovimentoResponse> saidasDoMes) {}

  public record MovimentoResponse(
      int dia, String descricao, String natureza, BigDecimal valor, boolean parcelado) {}

  public record LiberacaoResponse(
      String ultimoMes, String aPartirDe, List<String> compromissos, BigDecimal valorMensal) {}

  static ProjecaoResponse de(Projecao projecao) {
    return new ProjecaoResponse(
        projecao.meses().stream().map(ProjecaoResponse::de).toList(),
        projecao.liberacoes().stream().map(ProjecaoResponse::de).toList());
  }

  private static MesResponse de(MesProjetado mes) {
    List<MovimentoResponse> saidas =
        mes.movimentos().stream()
            .filter(m -> !m.natureza().ehEntrada())
            .sorted(Comparator.comparing(Movimento::dia))
            .map(
                m ->
                    new MovimentoResponse(
                        m.dia().valor(),
                        m.descricao(),
                        m.natureza().name(),
                        m.valor().valor(),
                        m.valorEmParcelas().ehPositivo()))
            .toList();
    return new MesResponse(
        mes.competencia().toString(),
        mes.receitas().valor(),
        mes.saidas().valor(),
        mes.parcelas().valor(),
        mes.saldo().valor(),
        mes.saldoAcumulado().valor(),
        mes.comprometimentoTotal().map(p -> p.valor()).orElse(null),
        mes.comprometimentoParcelas().map(p -> p.valor()).orElse(null),
        mes.comprometimentoTotalAcimaDoLimite(),
        mes.status().name(),
        saidas);
  }

  private static LiberacaoResponse de(EventoLiberacao e) {
    return new LiberacaoResponse(
        e.ultimoMes().toString(),
        e.aPartirDe().toString(),
        e.compromissos().stream().map(c -> c.replaceAll(" \\(\\d+/\\d+\\)$", "")).toList(),
        e.valorMensal().valor());
  }
}
