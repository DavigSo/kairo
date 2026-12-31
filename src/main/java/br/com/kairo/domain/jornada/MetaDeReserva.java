package br.com.kairo.domain.jornada;

import br.com.kairo.domain.shared.Money;

/** Marco já convertido em valor; {@code atingido} se a reserva atual já o cobre. */
public record MetaDeReserva(MarcoDeReserva marco, Money valor, boolean atingido) {}
