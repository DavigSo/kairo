package br.com.kairo.domain.identidade;

public record Usuario(String id, String nome, Email email) {

  public Usuario {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id obrigatório");
    }
    if (nome == null || nome.isBlank() || nome.strip().length() > 80) {
      throw new IllegalArgumentException("Nome deve ter de 1 a 80 caracteres");
    }
    if (email == null) {
      throw new IllegalArgumentException("E-mail obrigatório");
    }
    nome = nome.strip();
  }
}
