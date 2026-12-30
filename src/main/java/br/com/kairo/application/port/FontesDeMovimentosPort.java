package br.com.kairo.application.port;

import br.com.kairo.domain.projecao.FonteDeMovimentos;
import java.util.List;

/** Origem das fontes de movimentos de quem está consultando (hoje, dados de exemplo). */
public interface FontesDeMovimentosPort {

  List<FonteDeMovimentos> carregar();
}
