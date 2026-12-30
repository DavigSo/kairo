package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EspacoRepositorio;
import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Espaco;
import java.util.List;
import java.util.UUID;

public class CriarEspaco {

  private final EspacoRepositorio espacos;
  private final UsuarioRepositorio usuarios;

  public CriarEspaco(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    this.espacos = espacos;
    this.usuarios = usuarios;
  }

  public EspacoComMembros executar(String usuarioId, String nome) {
    var espaco = Espaco.compartilhado(UUID.randomUUID().toString(), nome, usuarioId);
    espacos.salvar(espaco);
    return EspacoComMembros.de(List.of(espaco), usuarios).get(0);
  }
}
