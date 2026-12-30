package br.com.kairo.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
class UsuarioJpa {

  @Id
  @Column(length = 36)
  String id;

  @Column(nullable = false, length = 80)
  String nome;

  @Column(nullable = false, unique = true, length = 254)
  String email;

  @Column(name = "senha_hash", nullable = false, length = 100)
  String senhaHash;

  protected UsuarioJpa() {}

  UsuarioJpa(String id, String nome, String email, String senhaHash) {
    this.id = id;
    this.nome = nome;
    this.email = email;
    this.senhaHash = senhaHash;
  }
}
