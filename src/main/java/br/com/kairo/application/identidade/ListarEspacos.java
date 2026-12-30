package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EspacoRepositorio;
import br.com.kairo.application.port.UsuarioRepositorio;
import java.util.List;

public class ListarEspacos {

  private final EspacoRepositorio espacos;
  private final UsuarioRepositorio usuarios;

  public ListarEspacos(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    this.espacos = espacos;
    this.usuarios = usuarios;
  }

  public List<EspacoComMembros> executar(String usuarioId) {
    return EspacoComMembros.de(espacos.doUsuario(usuarioId), usuarios);
  }
}
