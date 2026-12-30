package br.com.kairo.domain.cartao;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.AjustadorDeDia;
import br.com.kairo.domain.shared.AjustadorUltimoDiaDoMes;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Compra feita até o dia de fechamento (inclusive) entra na fatura que fecha no mês; depois, na
 * seguinte. O vencimento cai no mês do fechamento se o dia de vencimento for posterior ao de
 * fechamento; senão, no mês seguinte.
 */
public record Cartao(
    String id,
    String nome,
    DiaDoMes fechamento,
    DiaDoMes vencimento,
    List<CompraParcelada> compras)
    implements FonteDeMovimentos {

  private static final AjustadorDeDia AJUSTADOR = new AjustadorUltimoDiaDoMes();

  public Cartao {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(nome, "nome é obrigatório");
    Objects.requireNonNull(fechamento, "fechamento é obrigatório");
    Objects.requireNonNull(vencimento, "vencimento é obrigatório");
    compras = List.copyOf(compras == null ? List.of() : compras);
  }

  public Cartao comCompra(CompraParcelada compra) {
    List<CompraParcelada> novas = new ArrayList<>(compras);
    novas.add(compra);
    return new Cartao(id, nome, fechamento, vencimento, novas);
  }

  /** Competência em que vence a fatura que recebe a compra feita em {@code data}. */
  public Competencia competenciaDoVencimento(LocalDate data) {
    Competencia mesDaCompra = Competencia.de(data);
    LocalDate diaDoFechamento = AJUSTADOR.ajustar(mesDaCompra, fechamento);
    Competencia fechaEm = data.isAfter(diaDoFechamento) ? mesDaCompra.proxima() : mesDaCompra;
    return vencimento.valor() > fechamento.valor() ? fechaEm : fechaEm.proxima();
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    List<Movimento> movimentos = new ArrayList<>();
    for (CompraParcelada compra : compras) {
      int indice = competenciaDoVencimento(compra.dataCompra()).mesesAte(competencia);
      if (indice < 0 || indice >= compra.parcelas()) {
        continue;
      }
      Money valor = compra.valoresDasParcelas().get(indice);
      String descricao = nome + ": " + compra.descricao();
      if (compra.ehParcelada()) {
        descricao += " (" + (indice + 1) + "/" + compra.parcelas() + ")";
      }
      movimentos.add(
          Movimento.saida(
              Natureza.FATURA,
              compra.ehParcelada() ? compra.id() : null,
              descricao,
              valor,
              compra.ehParcelada() ? valor : Money.ZERO,
              vencimento));
    }
    return movimentos;
  }
}
