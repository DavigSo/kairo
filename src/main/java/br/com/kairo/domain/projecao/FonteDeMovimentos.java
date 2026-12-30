package br.com.kairo.domain.projecao;

import br.com.kairo.domain.shared.Competencia;
import java.util.List;

/** Qualquer coisa que gere entradas ou saídas numa competência (receita, despesa, acordo...). */
@FunctionalInterface
public interface FonteDeMovimentos {

  List<Movimento> movimentosEm(Competencia competencia);
}
