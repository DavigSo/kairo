package br.com.kairo.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Marcos serializados como "aaaa-mm:salarios" separados por vírgula. */
@Entity
@Table(name = "reserva_marcos")
class MarcosJpa {

  @Id
  @Column(name = "espaco_id", length = 36)
  String espacoId;

  @Column(nullable = false, length = 1000)
  String marcos;

  protected MarcosJpa() {}

  MarcosJpa(String espacoId, String marcos) {
    this.espacoId = espacoId;
    this.marcos = marcos;
  }
}
