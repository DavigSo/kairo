package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.Optional;

/** Números de um mês que as regras de saúde avaliam. Percentual vazio = mês sem renda. */
public record IndicadoresMes(
    Money receitas,
    Money saidas,
    Money parcelas,
    Money saldo,
    Optional<Percentual> comprometimentoParcelas) {}
