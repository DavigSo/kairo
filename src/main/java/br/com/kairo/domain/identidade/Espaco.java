package br.com.kairo.domain.identidade;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Espaco(String id, String nome, TipoEspaco tipo, List<Membro> membros) {

  public Espaco {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id obrigatório");
    }
    if (nome == null || nome.isBlank() || nome.strip().length() > 80) {
      throw new IllegalArgumentException("Nome deve ter de 1 a 80 caracteres");
    }
    if (tipo == null) {
      throw new IllegalArgumentException("Tipo obrigatório");
    }
    nome = nome.strip();
    membros = List.copyOf(membros);
  }

  public static Espaco pessoal(String id, String donoId) {
    return new Espaco(id, "Pessoal", TipoEspaco.PESSOAL, List.of(new Membro(donoId, Papel.DONO)));
  }

  public static Espaco compartilhado(String id, String nome, String donoId) {
    return new Espaco(id, nome, TipoEspaco.COMPARTILHADO, List.of(new Membro(donoId, Papel.DONO)));
  }

  public Optional<Papel> papelDe(String usuarioId) {
    return membros.stream()
        .filter(m -> m.usuarioId().equals(usuarioId))
        .map(Membro::papel)
        .findFirst();
  }

  /** Só o dono de um espaço compartilhado adiciona participantes. */
  public void verificarPodeAdicionarMembro(String solicitanteId) {
    if (tipo == TipoEspaco.PESSOAL) {
      throw new AcessoNegadoException("Espaço pessoal não aceita participantes");
    }
    if (papelDe(solicitanteId).orElse(null) != Papel.DONO) {
      throw new AcessoNegadoException("Apenas o dono pode adicionar participantes");
    }
  }

  public Espaco comMembro(String solicitanteId, String novoUsuarioId) {
    verificarPodeAdicionarMembro(solicitanteId);
    if (papelDe(novoUsuarioId).isPresent()) {
      throw new MembroJaExisteException();
    }
    var novos = new ArrayList<>(membros);
    novos.add(new Membro(novoUsuarioId, Papel.MEMBRO));
    return new Espaco(id, nome, tipo, novos);
  }
}
