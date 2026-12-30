package br.com.kairo.domain.consultor;

import br.com.kairo.domain.divida.Price;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Compra hipotética. À vista sai do mês informado; parcelada gera {@code parcelas} saídas mensais a
 * partir dele, pela tabela Price se houver juros.
 */
public record CompraSimulada(
    String descricao,
    Money valor,
    int parcelas,
    Percentual taxaMensal,
    Competencia primeiraParcelaEm,
    DiaDoMes dia)
    implements FonteDeMovimentos {

  private static final String CHAVE = "simulacao";

  public CompraSimulada {
    Objects.requireNonNull(descricao, "descrição é obrigatória");
    Objects.requireNonNull(valor, "valor é obrigatório");
    Objects.requireNonNull(taxaMensal, "taxa é obrigatória");
    Objects.requireNonNull(primeiraParcelaEm, "mês da compra é obrigatório");
    Objects.requireNonNull(dia, "dia é obrigatório");
    if (!valor.ehPositivo()) {
      throw new IllegalArgumentException("o valor da compra deve ser positivo");
    }
    if (parcelas < 1) {
      throw new IllegalArgumentException("a compra precisa de ao menos 1 parcela");
    }
  }

  public boolean aVista() {
    return parcelas == 1;
  }

  public List<Money> valoresDasParcelas() {
    if (aVista()) {
      return List.of(valor);
    }
    if (taxaMensal.valor().signum() == 0) {
      return valor.dividir(parcelas);
    }
    return Collections.nCopies(parcelas, Price.parcela(valor, taxaMensal, parcelas));
  }

  public Money totalPago() {
    return Money.somaDe(valoresDasParcelas());
  }

  public Money jurosTotais() {
    return totalPago().subtrair(valor);
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    int indice = primeiraParcelaEm.mesesAte(competencia);
    if (indice < 0 || indice >= parcelas) {
      return List.of();
    }
    Money parcela = valoresDasParcelas().get(indice);
    if (aVista()) {
      return List.of(
          Movimento.saida(
              Natureza.AVULSO, null, "Simulação: " + descricao, parcela, Money.ZERO, dia));
    }
    return List.of(
        Movimento.saida(
            Natureza.PARCELA_DIVIDA,
            CHAVE,
            "Simulação: " + descricao + " (" + (indice + 1) + "/" + parcelas + ")",
            parcela,
            parcela,
            dia));
  }
}
