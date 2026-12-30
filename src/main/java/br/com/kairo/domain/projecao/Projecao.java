package br.com.kairo.domain.projecao;

import java.util.List;

public record Projecao(List<MesProjetado> meses, List<EventoLiberacao> liberacoes) {

  public Projecao {
    meses = List.copyOf(meses);
    liberacoes = List.copyOf(liberacoes);
  }
}
