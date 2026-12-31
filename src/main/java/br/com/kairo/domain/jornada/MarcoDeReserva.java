package br.com.kairo.domain.jornada;

import br.com.kairo.domain.shared.Competencia;
import java.util.Objects;

/** Meta intermediária da reserva: {@code salarios} salários mensais guardados até {@code ate}. */
public record MarcoDeReserva(Competencia ate, int salarios) {

  public MarcoDeReserva {
    Objects.requireNonNull(ate, "o prazo do marco é obrigatório");
    if (salarios < 1) {
      throw new IllegalArgumentException("o marco deve ter ao menos 1 salário");
    }
  }
}
