package br.com.kairo.application.cadastro;

import br.com.kairo.application.cadastro.ItemCadastro.AcordoCad;
import br.com.kairo.application.cadastro.ItemCadastro.CartaoCad;
import br.com.kairo.application.cadastro.ItemCadastro.DespesaCad;
import br.com.kairo.application.cadastro.ItemCadastro.DividaCad;
import br.com.kairo.application.cadastro.ItemCadastro.ReceitaCad;
import br.com.kairo.domain.acordo.AcordoParcelado;
import br.com.kairo.domain.cartao.Cartao;
import br.com.kairo.domain.cartao.CompraParcelada;
import br.com.kairo.domain.despesa.DespesaFixa;
import br.com.kairo.domain.divida.Divida;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.receita.PagamentoPrevisto;
import br.com.kairo.domain.receita.Receita;
import br.com.kairo.domain.receita.TipoReceita;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Converte itens cadastrados em fontes de movimentos; as regras do domínio validam os dados. */
public final class Montador {

  private Montador() {}

  /** Vazio para dívida sem plano de pagamento (não entra na projeção). */
  public static Optional<FonteDeMovimentos> montar(ItemCadastro item) {
    exigirTexto(item.nome(), "nome");
    return switch (item) {
      case ReceitaCad r -> Optional.of(receita(r));
      case DespesaCad d -> Optional.of(despesa(d));
      case CartaoCad c -> Optional.of(cartao(c));
      case AcordoCad a -> Optional.of(acordo(a));
      case DividaCad d -> divida(d);
    };
  }

  private static Receita receita(ReceitaCad r) {
    if (r.pagamentos() == null || r.pagamentos().isEmpty()) {
      throw new IllegalArgumentException("informe ao menos um pagamento");
    }
    List<PagamentoPrevisto> pagamentos =
        r.pagamentos().stream()
            .map(p -> new PagamentoPrevisto(DiaDoMes.de(p.dia()), dinheiro(p.valor())))
            .toList();
    return Receita.mensal(
        r.id(),
        TipoReceita.valueOf(Objects.requireNonNull(r.tipoReceita(), "tipo é obrigatório")),
        r.nome(),
        Competencia.de(r.desde()),
        r.ate() == null ? null : Competencia.de(r.ate()),
        pagamentos);
  }

  private static DespesaFixa despesa(DespesaCad d) {
    var dia = DiaDoMes.de(d.dia());
    var desde = Competencia.de(d.desde());
    return d.variavel()
        ? DespesaFixa.variavel(d.id(), d.nome(), dia, dinheiro(d.valor()), desde, Map.of())
        : DespesaFixa.fixa(d.id(), d.nome(), dia, dinheiro(d.valor()), desde);
  }

  private static Cartao cartao(CartaoCad c) {
    var cartao =
        new Cartao(
            c.id(), c.nome(), DiaDoMes.de(c.fechamento()), DiaDoMes.de(c.vencimento()), List.of());
    var compras = c.compras() == null ? List.<ItemCadastro.Compra>of() : c.compras();
    for (int i = 0; i < compras.size(); i++) {
      var compra = compras.get(i);
      cartao =
          cartao.comCompra(
              new CompraParcelada(
                  compra.id() == null ? c.id() + "-" + i : compra.id(),
                  compra.descricao(),
                  dinheiro(compra.total()),
                  compra.parcelas(),
                  Objects.requireNonNull(compra.data(), "data da compra é obrigatória")));
    }
    return cartao;
  }

  private static AcordoParcelado acordo(AcordoCad a) {
    return new AcordoParcelado(
        a.id(),
        a.nome(),
        dinheiro(a.valorParcela()),
        a.totalParcelas(),
        a.parcelasPagas(),
        Competencia.de(a.proximaParcelaEm()),
        DiaDoMes.de(a.dia()));
  }

  private static Optional<FonteDeMovimentos> divida(DividaCad d) {
    if (dinheiro(d.saldo()).ehZero()) {
      throw new IllegalArgumentException("o saldo devedor deve ser positivo");
    }
    if (d.semPlano()) {
      return Optional.empty();
    }
    return Optional.of(
        new Divida(
            d.id(),
            d.nome(),
            dinheiro(d.saldo()),
            d.taxaMensal() == null ? Percentual.ZERO : new Percentual(d.taxaMensal()),
            dinheiro(d.parcela()),
            Competencia.de(
                Objects.requireNonNull(d.proximaParcelaEm(), "próxima parcela é obrigatória")),
            DiaDoMes.de(Objects.requireNonNull(d.vencimento(), "vencimento é obrigatório"))));
  }

  private static Money dinheiro(BigDecimal valor) {
    return Money.de(Objects.requireNonNull(valor, "valor é obrigatório"));
  }

  private static void exigirTexto(String texto, String campo) {
    if (texto == null || texto.isBlank() || texto.length() > 80) {
      throw new IllegalArgumentException(campo + " deve ter de 1 a 80 caracteres");
    }
  }
}
