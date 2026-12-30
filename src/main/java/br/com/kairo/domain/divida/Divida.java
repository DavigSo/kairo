package br.com.kairo.domain.divida;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.Movimento;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Dívida com juros e parcela mensal informada. Cada parcela paga os juros do mês sobre o saldo e
 * amortiza o resto; a última parcela é menor se o saldo acabar antes.
 */
public record Divida(
    String id,
    String credor,
    Money saldoDevedor,
    Percentual taxaMensal,
    Money parcelaMensal,
    Competencia proximaParcelaEm,
    DiaDoMes vencimento)
    implements FonteDeMovimentos {

  private static final int LIMITE_DE_PARCELAS = 600;

  public Divida {
    Objects.requireNonNull(id, "id é obrigatório");
    Objects.requireNonNull(credor, "credor é obrigatório");
    Objects.requireNonNull(saldoDevedor, "saldo devedor é obrigatório");
    Objects.requireNonNull(taxaMensal, "taxa é obrigatória");
    Objects.requireNonNull(parcelaMensal, "parcela é obrigatória");
    Objects.requireNonNull(proximaParcelaEm, "competência da próxima parcela é obrigatória");
    Objects.requireNonNull(vencimento, "vencimento é obrigatório");
    if (!saldoDevedor.ehPositivo() || !parcelaMensal.ehPositivo()) {
      throw new IllegalArgumentException("saldo devedor e parcela devem ser positivos");
    }
    cronograma(saldoDevedor, taxaMensal, parcelaMensal, proximaParcelaEm);
  }

  public List<ParcelaDivida> cronograma() {
    return cronograma(saldoDevedor, taxaMensal, parcelaMensal, proximaParcelaEm);
  }

  public Competencia quitadaEm() {
    List<ParcelaDivida> parcelas = cronograma();
    return parcelas.get(parcelas.size() - 1).competencia();
  }

  public Money jurosTotais() {
    return Money.somaDe(cronograma().stream().map(ParcelaDivida::juros).toList());
  }

  @Override
  public List<Movimento> movimentosEm(Competencia competencia) {
    int indice = proximaParcelaEm.mesesAte(competencia);
    List<ParcelaDivida> parcelas = cronograma();
    if (indice < 0 || indice >= parcelas.size()) {
      return List.of();
    }
    ParcelaDivida parcela = parcelas.get(indice);
    return List.of(
        Movimento.saida(
            Natureza.PARCELA_DIVIDA,
            id,
            credor + " (" + parcela.numero() + "/" + parcelas.size() + ")",
            parcela.valor(),
            parcela.valor(),
            vencimento));
  }

  private static List<ParcelaDivida> cronograma(
      Money saldoInicial, Percentual taxa, Money parcelaMensal, Competencia inicio) {
    List<ParcelaDivida> parcelas = new ArrayList<>();
    Money saldo = saldoInicial;
    while (saldo.ehPositivo()) {
      if (parcelas.size() >= LIMITE_DE_PARCELAS) {
        throw new IllegalArgumentException("a dívida não é quitada em um prazo razoável");
      }
      Money juros = saldo.aplicar(taxa);
      if (!parcelaMensal.maiorQue(juros)) {
        throw new IllegalArgumentException("a parcela não cobre os juros do mês");
      }
      Money devido = saldo.somar(juros);
      Money valor = parcelaMensal.maiorQue(devido) ? devido : parcelaMensal;
      Money amortizacao = valor.subtrair(juros);
      saldo = saldo.subtrair(amortizacao);
      parcelas.add(
          new ParcelaDivida(
              parcelas.size() + 1, inicio.mais(parcelas.size()), valor, juros, amortizacao, saldo));
    }
    return parcelas;
  }
}
