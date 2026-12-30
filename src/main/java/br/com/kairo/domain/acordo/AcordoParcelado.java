package br.com.kairo.domain.acordo;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Objects;

/**
 * Acordo com parcelas de valor fixo. {@code parcelasPagas} permite cadastrar um acordo já em
 * andamento; {@code proximaParcelaEm} é a competência da primeira parcela ainda em aberto.
 */
public record AcordoParcelado(
    String id,
    String credor,
    Money valorParcela,
    int totalParcelas,
    int parcelasPagas,
    Competencia proximaParcelaEm,
    DiaDoMes vencimento)
    implements FonteDeMovimentos {

  public AcordoParcelado {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(credor, "credor é obrigatório");
    Objects.requireNonNull(valorParcela, "valor da parcela é obrigatório");
    Objects.requireNonNull(proximaParcelaEm, "competência da próxima parcela é obrigatória");
    Objects.requireNonNull(vencimento, "vencimento é obrigatório");
    if (!valorParcela.ehPositivo()) {
      throw new IllegalArgumentException("o valor da parcela deve ser positivo");
    }
    if (totalParcelas < 1) {
      throw new IllegalArgumentException("o acordo precisa de ao menos 1 parcela");
    }
    if (parcelasPagas < 0 || parcelasPagas > totalParcelas) {
      throw new IllegalArgumentException("parcelas pagas deve estar entre 0 e o total");
    }
  }

  public int parcelasRestantes() {
    return totalParcelas - parcelasPagas;
  }

  public Money saldoDevedor() {
    return valorParcela.vezes(parcelasRestantes());
  }

  /** Última competência com parcela em aberto; vazio se o acordo já está quitado. */
  public java.util.Optional<Competencia> ultimaParcelaEm() {
    return parcelasRestantes() == 0
        ? java.util.Optional.empty()
        : java.util.Optional.of(proximaParcelaEm.mais(parcelasRestantes() - 1));
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    int indice = proximaParcelaEm.mesesAte(competencia);
    if (indice < 0 || indice >= parcelasRestantes()) {
      return List.of();
    }
    int numero = parcelasPagas + indice + 1;
    return List.of(
        Movimento.saida(
            Natureza.ACORDO,
            id,
            "Acordo " + credor + " (" + numero + "/" + totalParcelas + ")",
            valorParcela,
            valorParcela,
            vencimento));
  }
}
