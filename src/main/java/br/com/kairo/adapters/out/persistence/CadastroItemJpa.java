package br.com.kairo.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cadastro_item")
class CadastroItemJpa {

  @Id
  @Column(length = 36)
  String id;

  @Column(name = "espaco_id", nullable = false, length = 36)
  String espacoId;

  @Column(nullable = false, length = 20)
  String tipo;

  @Column(nullable = false, length = 20000)
  String dados;

  protected CadastroItemJpa() {}

  CadastroItemJpa(String id, String espacoId, String tipo, String dados) {
    this.id = id;
    this.espacoId = espacoId;
    this.tipo = tipo;
    this.dados = dados;
  }
}
