package br.com.kairo.domain.divida;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;

public record ParcelaDivida(
    int numero,
    Competencia competencia,
    Money valor,
    Money juros,
    Money amortizacao,
    Money saldoApos) {}
