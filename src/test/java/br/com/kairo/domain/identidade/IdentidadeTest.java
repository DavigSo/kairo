package br.com.kairo.domain.identidade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class IdentidadeTest {

  @Test
  void emailEhNormalizado() {
    assertThat(Email.de("  Ana@Exemplo.COM ").valor()).isEqualTo("ana@exemplo.com");
    assertThat(Email.de("a@b.co")).hasToString("a@b.co");
  }

  @Test
  void emailInvalidoEhRejeitado() {
    assertThatThrownBy(() -> Email.de(null)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Email.de("sem-arroba")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Email.de("a@b")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Email.de("a".repeat(250) + "@b.co"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void usuarioValidaCampos() {
    var email = Email.de("a@b.co");
    assertThat(new Usuario("1", "  Ana ", email).nome()).isEqualTo("Ana");
    assertThatThrownBy(() -> new Usuario("", "Ana", email))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Usuario("1", " ", email))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Usuario("1", "x".repeat(81), email))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Usuario("1", "Ana", null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void espacoPessoalTemSoODono() {
    var espaco = Espaco.pessoal("e1", "u1");
    assertThat(espaco.tipo()).isEqualTo(TipoEspaco.PESSOAL);
    assertThat(espaco.papelDe("u1")).contains(Papel.DONO);
    assertThat(espaco.papelDe("u2")).isEmpty();
  }

  @Test
  void espacoValidaCampos() {
    assertThatThrownBy(() -> new Espaco("", "X", TipoEspaco.PESSOAL, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Espaco("e", " ", TipoEspaco.PESSOAL, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Espaco("e", "X", null, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void donoAdicionaMembroEmEspacoCompartilhado() {
    var espaco = Espaco.compartilhado("e1", "Casa", "u1").comMembro("u1", "u2");
    assertThat(espaco.papelDe("u2")).contains(Papel.MEMBRO);
    assertThat(espaco.membros()).hasSize(2);
  }

  @Test
  void membroNaoAdicionaOutros() {
    var espaco = Espaco.compartilhado("e1", "Casa", "u1").comMembro("u1", "u2");
    assertThatThrownBy(() -> espaco.comMembro("u2", "u3"))
        .isInstanceOf(AcessoNegadoException.class);
    assertThatThrownBy(() -> espaco.comMembro("estranho", "u3"))
        .isInstanceOf(AcessoNegadoException.class);
  }

  @Test
  void espacoPessoalNaoAceitaMembros() {
    assertThatThrownBy(() -> Espaco.pessoal("e1", "u1").comMembro("u1", "u2"))
        .isInstanceOf(AcessoNegadoException.class);
  }

  @Test
  void naoAdicionaMembroDuplicado() {
    var espaco = Espaco.compartilhado("e1", "Casa", "u1");
    assertThatThrownBy(() -> espaco.comMembro("u1", "u1"))
        .isInstanceOf(MembroJaExisteException.class);
  }
}
