package br.com.kairo.application.port;

import br.com.kairo.domain.identidade.Espaco;
import java.util.List;
import java.util.Optional;

public interface EspacoRepositorio {

  void salvar(Espaco espaco);

  Optional<Espaco> porId(String id);

  List<Espaco> doUsuario(String usuarioId);
}
