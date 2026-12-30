package br.com.kairo.domain.cartao;

import br.com.kairo.domain.shared.Money;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/** Compra no cartão; {@code parcelas == 1} é compra à vista (não conta como parcelamento). */
public record CompraParcelada(
    String id, String descricao, Money valorTotal, int parcelas, LocalDate dataCompra) {

  public CompraParcelada {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(descricao, "descrição é obrigatória");
    Objects.requireNonNull(valorTotal, "valor total é obrigatório");
    Objects.requireNonNull(dataCompra, "data da compra é obrigatória");
    if (!valorTotal.ehPositivo()) {
      throw new IllegalArgumentException("o valor da compra deve ser positivo");
    }
    if (parcelas < 1) {
      throw new IllegalArgumentException("a compra precisa de ao menos 1 parcela");
    }
  }

  public boolean ehParcelada() {
    return parcelas > 1;
  }

  /** A soma das parcelas é sempre igual ao valor total (centavos sobrantes vão às primeiras). */
  public List<Money> valoresDasParcelas() {
    return valorTotal.dividir(parcelas);
  }
}
