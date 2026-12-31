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
 * Proposta de renegociação de uma dívida: desconto sobre o saldo, entrada paga em {@code mes} e o
 * restante em {@code parcelas}. Com entrada, a 1ª parcela vem no mês seguinte; sem entrada, em
 * {@code mes}.
 */
public record Renegociacao(
    String descricao,
    Money saldo,
    Percentual desconto,
    Money entrada,
    int parcelas,
    Percentual taxaMensal,
    Competencia mes,
    DiaDoMes dia)
    implements FonteDeMovimentos {

  private static final String CHAVE = "renegociacao";

  public Renegociacao {
    Objects.requireNonNull(descricao, "descrição é obrigatória");
    Objects.requireNonNull(saldo, "saldo é obrigatório");
    Objects.requireNonNull(desconto, "desconto é obrigatório");
    Objects.requireNonNull(entrada, "entrada é obrigatória");
    Objects.requireNonNull(taxaMensal, "taxa é obrigatória");
    Objects.requireNonNull(mes, "mês é obrigatório");
    Objects.requireNonNull(dia, "dia é obrigatório");
    if (!saldo.ehPositivo()) {
      throw new IllegalArgumentException("o saldo da dívida deve ser positivo");
    }
    if (desconto.maiorQue(Percentual.CEM)) {
      throw new IllegalArgumentException("o desconto não pode passar de 100%");
    }
    if (entrada.ehNegativo()) {
      throw new IllegalArgumentException("a entrada não pode ser negativa");
    }
    if (parcelas < 1) {
      throw new IllegalArgumentException("a proposta precisa de ao menos 1 parcela");
    }
    if (!valorNegociado(saldo, desconto).maiorQue(entrada)) {
      throw new IllegalArgumentException("a entrada deve ser menor que o valor negociado");
    }
  }

  private static Money valorNegociado(Money saldo, Percentual desconto) {
    return saldo.subtrair(saldo.aplicar(desconto));
  }

  public Money valorNegociado() {
    return valorNegociado(saldo, desconto);
  }

  public Money financiado() {
    return valorNegociado().subtrair(entrada);
  }

  public List<Money> valoresDasParcelas() {
    if (taxaMensal.valor().signum() == 0) {
      return financiado().dividir(parcelas);
    }
    return Collections.nCopies(parcelas, Price.parcela(financiado(), taxaMensal, parcelas));
  }

  public Money totalPago() {
    return entrada.somar(Money.somaDe(valoresDasParcelas()));
  }

  /** Positivo quando a proposta custa menos que o saldo atual. */
  public Money economia() {
    return saldo.subtrair(totalPago());
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    int indice = mes.mesesAte(competencia);
    boolean temEntrada = entrada.ehPositivo();
    if (temEntrada && indice == 0) {
      return List.of(
          Movimento.saida(
              Natureza.AVULSO,
              null,
              "Renegociação: entrada de " + descricao,
              entrada,
              Money.ZERO,
              dia));
    }
    int k = temEntrada ? indice - 1 : indice;
    if (k < 0 || k >= parcelas) {
      return List.of();
    }
    Money parcela = valoresDasParcelas().get(k);
    return List.of(
        Movimento.saida(
            Natureza.PARCELA_DIVIDA,
            CHAVE,
            "Renegociação: " + descricao + " (" + (k + 1) + "/" + parcelas + ")",
            parcela,
            parcela,
            dia));
  }
}
