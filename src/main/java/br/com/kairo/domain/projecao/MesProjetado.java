package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Percentuais vazios indicam mês sem renda. */
public record MesProjetado(
    Competencia competencia,
    Money receitas,
    Money saidas,
    Money parcelas,
    Map<Natureza, Money> saidasPorNatureza,
    Money saldo,
    Money saldoAcumulado,
    Optional<Percentual> comprometimentoTotal,
    Optional<Percentual> comprometimentoParcelas,
    boolean comprometimentoTotalAcimaDoLimite,
    StatusMes status,
    List<Movimento> movimentos) {

  public MesProjetado {
    saidasPorNatureza = Map.copyOf(saidasPorNatureza);
    movimentos = List.copyOf(movimentos);
  }

  public Money saidasDe(Natureza natureza) {
    return saidasPorNatureza.getOrDefault(natureza, Money.ZERO);
  }
}
