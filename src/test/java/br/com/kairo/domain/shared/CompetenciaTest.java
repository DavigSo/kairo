package br.com.kairo.domain.shared;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CompetenciaTest {

  @Test
  void navegaEntreMeses() {
    var dezembro = Competencia.de(2026, 12);
    assertThat(dezembro.proxima()).isEqualTo(Competencia.de(2027, 1));
    assertThat(dezembro.anterior()).isEqualTo(Competencia.de(2026, 11));
    assertThat(dezembro.mais(14)).isEqualTo(Competencia.de(2028, 2));
    assertThat(dezembro.menos(12)).isEqualTo(Competencia.de(2025, 12));
  }

  @Test
  void mesesAteEComparacoes() {
    var a = Competencia.de(2026, 12);
    var b = Competencia.de(2027, 5);
    assertThat(a.mesesAte(b)).isEqualTo(5);
    assertThat(b.mesesAte(a)).isEqualTo(-5);
    assertThat(a.antesDe(b)).isTrue();
    assertThat(b.depoisDe(a)).isTrue();
    assertThat(a).isLessThan(b);
  }

  @Test
  void geraCompetenciasConsecutivas() {
    assertThat(Competencia.de(2026, 11).proximas(3))
        .containsExactly(
            Competencia.de(2026, 11), Competencia.de(2026, 12), Competencia.de(2027, 1));
    assertThat(Competencia.de(2026, 11).proximas(0)).isEmpty();
    assertThatThrownBy(() -> Competencia.de(2026, 11).proximas(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void criaAPartirDeTextoEData() {
    assertThat(Competencia.de("2027-05")).isEqualTo(Competencia.de(2027, 5));
    assertThat(Competencia.de(LocalDate.of(2027, 5, 31))).isEqualTo(Competencia.de(2027, 5));
    assertThat(Competencia.de(2027, 5)).hasToString("2027-05");
    assertThat(Competencia.de(2027, 5).ano()).isEqualTo(2027);
    assertThat(Competencia.de(2027, 5).mes()).isEqualTo(5);
  }
}
