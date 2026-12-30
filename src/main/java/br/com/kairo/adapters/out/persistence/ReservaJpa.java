package br.com.kairo.adapters.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "reserva_espaco")
class ReservaJpa {

  @Id
  @Column(name = "espaco_id", length = 36)
  String espacoId;

  @Column(nullable = false, precision = 14, scale = 2)
  BigDecimal valor;

  protected ReservaJpa() {}

  ReservaJpa(String espacoId, BigDecimal valor) {
    this.espacoId = espacoId;
    this.valor = valor;
  }
}
