package br.com.kairo.adapters.in.web;

import br.com.kairo.domain.projecao.EventoLiberacao;
import br.com.kairo.domain.projecao.MesProjetado;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Projecao;
import br.com.kairo.domain.shared.Competencia;
import java.math.BigDecimal;
import java.time.LocalDate;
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

  /** {@code pago}: no mês atual, vencimento em dia anterior a hoje (não muda o saldo). */
  public record MovimentoResponse(
      int dia,
      String descricao,
      String natureza,
      BigDecimal valor,
      boolean parcelado,
      boolean pago) {}

  public record LiberacaoResponse(
      String ultimoMes, String aPartirDe, List<String> compromissos, BigDecimal valorMensal) {}

  static ProjecaoResponse de(Projecao projecao, LocalDate hoje) {
    return new ProjecaoResponse(
        projecao.meses().stream().map(m -> de(m, hoje)).toList(),
        projecao.liberacoes().stream().map(ProjecaoResponse::de).toList());
  }

  private static MesResponse de(MesProjetado mes, LocalDate hoje) {
    boolean mesAtual = mes.competencia().equals(Competencia.de(hoje));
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
                        m.valorEmParcelas().ehPositivo(),
                        mesAtual && m.dia().valor() < hoje.getDayOfMonth()))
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
