package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EspacoRepositorio;
import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Email;

public class AdicionarMembro {

  private final EspacoRepositorio espacos;
  private final UsuarioRepositorio usuarios;

  public AdicionarMembro(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    this.espacos = espacos;
    this.usuarios = usuarios;
  }

  public void executar(String solicitanteId, String espacoId, String email) {
    var espaco =
        espacos
            .porId(espacoId)
            .filter(e -> e.papelDe(solicitanteId).isPresent())
            .orElseThrow(() -> new NaoEncontradoException("Espaço não encontrado"));
    espaco.verificarPodeAdicionarMembro(solicitanteId);
    var convidado =
        usuarios
            .porEmail(Email.de(email))
            .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado"));
    espacos.salvar(espaco.comMembro(solicitanteId, convidado.usuario().id()));
  }
}
