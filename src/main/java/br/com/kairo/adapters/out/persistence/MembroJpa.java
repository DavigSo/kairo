package br.com.kairo.adapters.out.persistence;

import br.com.kairo.domain.identidade.Papel;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
class MembroJpa {

  @Column(name = "usuario_id", nullable = false, length = 36)
  String usuarioId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  Papel papel;

  protected MembroJpa() {}

  MembroJpa(String usuarioId, Papel papel) {
    this.usuarioId = usuarioId;
    this.papel = papel;
  }
}
