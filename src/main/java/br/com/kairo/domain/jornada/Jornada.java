package br.com.kairo.domain.jornada;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.Optional;

/** Datas vazias significam que não foram alcançadas dentro do horizonte projetado. */
public record Jornada(
    EtapaJornada etapa,
    Optional<Competencia> dataSemDividas,
    Money reservaAtual,
    Money reservaMeta,
    Optional<Competencia> reservaEstimativa) {}
