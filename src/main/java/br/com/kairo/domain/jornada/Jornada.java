package br.com.kairo.domain.jornada;

import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Optional;

/**
 * {@code reservaMeta} é o valor do primeiro marco ainda não atingido (ou do último, se todos
 * foram); {@code reservaEstimativa} refere-se a esse marco. Datas vazias: fora do horizonte
 * projetado.
 */
public record Jornada(
    EtapaJornada etapa,
    Optional<Competencia> dataSemDividas,
    Money reservaAtual,
    Money reservaMeta,
    Optional<Competencia> reservaEstimativa,
    List<MetaDeReserva> metas) {}
