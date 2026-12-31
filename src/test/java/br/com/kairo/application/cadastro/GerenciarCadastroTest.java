package br.com.kairo.application.cadastro;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import br.com.kairo.application.cadastro.ItemCadastro.DespesaCad;
import br.com.kairo.application.identidade.AcessoAoEspaco;
import br.com.kairo.application.port.CadastroRepositorio;
import br.com.kairo.domain.jornada.MarcoDeReserva;
import br.com.kairo.domain.shared.Competencia;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class GerenciarCadastroTest {

  private final CadastroRepositorio repositorio = mock(CadastroRepositorio.class);
  private final GerenciarCadastro gerenciar =
      new GerenciarCadastro(repositorio, mock(AcessoAoEspaco.class));

  private static DespesaCad despesa(String desde) {
    return new DespesaCad("x", "Davi", "Aluguel", 10, new BigDecimal("100"), false, desde);
  }

  @Test
  void importarGravaTudoDeUmaVez() {
    gerenciar.importar("u", "e", List.of(despesa("2027-01"), despesa("2027-02")), null);

    verify(repositorio).importar(any(), any(), any());
  }

  @Test
  void importarComItemInvalidoNaoGravaNada() {
    var itens = List.<ItemCadastro>of(despesa("2027-01"), despesa(null));

    assertThatThrownBy(() -> gerenciar.importar("u", "e", itens, null))
        .isInstanceOf(IllegalArgumentException.class);
    verify(repositorio, never()).importar(any(), any(), any());
    verify(repositorio, never()).salvar(any(), any());
  }

  @Test
  void importarRejeitaReservaNegativa() {
    assertThatThrownBy(() -> gerenciar.importar("u", "e", List.of(), new BigDecimal("-1")))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void marcosComPrazoRepetidoSaoRejeitados() {
    var marco = new MarcoDeReserva(Competencia.de(2027, 6), 1);

    assertThatThrownBy(() -> gerenciar.definirMarcos("u", "e", List.of(marco, marco)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
