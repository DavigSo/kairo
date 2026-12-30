package br.com.kairo.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DiaDoMesTest {

  private final AjustadorDeDia ajustador = new AjustadorUltimoDiaDoMes();

  @Test
  void aceitaDe1a31() {
    assertThat(DiaDoMes.de(1).valor()).isEqualTo(1);
    assertThat(DiaDoMes.de(31).valor()).isEqualTo(31);
    assertThat(DiaDoMes.de(10)).isLessThan(DiaDoMes.de(15));
  }

  @Test
  void rejeitaForaDoIntervalo() {
    assertThatThrownBy(() -> DiaDoMes.de(0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> DiaDoMes.de(32)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void ajustadorMantemDiaExistente() {
    assertThat(ajustador.ajustar(Competencia.de(2027, 5), DiaDoMes.de(15)))
        .isEqualTo(LocalDate.of(2027, 5, 15));
  }

  @Test
  void ajustadorUsaUltimoDiaQuandoODiaNaoExiste() {
    assertThat(ajustador.ajustar(Competencia.de(2027, 2), DiaDoMes.de(31)))
        .isEqualTo(LocalDate.of(2027, 2, 28));
    assertThat(ajustador.ajustar(Competencia.de(2028, 2), DiaDoMes.de(30)))
        .isEqualTo(LocalDate.of(2028, 2, 29));
    assertThat(ajustador.ajustar(Competencia.de(2027, 4), DiaDoMes.de(31)))
        .isEqualTo(LocalDate.of(2027, 4, 30));
  }
}
