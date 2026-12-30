package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EspacoRepositorio;

/** Garante que o usuário participa do espaço; quem não participa nem sabe que ele existe. */
public class AcessoAoEspaco {

  private final EspacoRepositorio espacos;

  public AcessoAoEspaco(EspacoRepositorio espacos) {
    this.espacos = espacos;
  }

  public void exigir(String usuarioId, String espacoId) {
    espacos
        .porId(espacoId)
        .filter(e -> e.papelDe(usuarioId).isPresent())
        .orElseThrow(() -> new NaoEncontradoException("Espaço não encontrado"));
  }
}
