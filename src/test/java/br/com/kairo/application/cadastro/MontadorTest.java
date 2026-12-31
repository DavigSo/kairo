package br.com.kairo.application.cadastro;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.application.cadastro.ItemCadastro.AcordoCad;
import br.com.kairo.application.cadastro.ItemCadastro.CartaoCad;
import br.com.kairo.application.cadastro.ItemCadastro.Compra;
import br.com.kairo.application.cadastro.ItemCadastro.DespesaCad;
import br.com.kairo.application.cadastro.ItemCadastro.DividaCad;
import br.com.kairo.application.cadastro.ItemCadastro.Pagamento;
import br.com.kairo.application.cadastro.ItemCadastro.ReceitaCad;
import br.com.kairo.domain.shared.Competencia;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class MontadorTest {

  private static final BigDecimal CEM = new BigDecimal("100.00");

  private static ReceitaCad receita(String tipo, String desde, List<Pagamento> pagamentos) {
    return new ReceitaCad("r", "Davi", "Salário", tipo, desde, null, pagamentos);
  }

  @Test
  void montaCadaTipoDeItem() {
    var itens =
        List.<ItemCadastro>of(
            receita("SALARIO", "2027-01", List.of(new Pagamento(5, CEM))),
            new DespesaCad("d", "Davi", "Aluguel", 10, CEM, false, "2027-01"),
            new DespesaCad("v", "Davi", "Feira", 10, CEM, true, "2027-01"),
            new CartaoCad(
                "c",
                "Davi",
                "Nubank",
                4,
                11,
                List.of(new Compra(null, "TV", CEM, 2, LocalDate.of(2027, 1, 2)))),
            new AcordoCad("a", "Davi", "Rafha", CEM, 5, 0, "2027-01", 10),
            new DividaCad("p", "Davi", "Faculdade", CEM, null, CEM, "2027-01", 15));

    for (var item : itens) {
      var fonte = Montador.montar(item).orElseThrow();
      assertThat(fonte.movimentosEm(Competencia.de(2027, 1))).isNotNull();
    }
  }

  @Test
  void cartaoSemComprasEValido() {
    var cartao = new CartaoCad("c", "Davi", "Nubank", 4, 11, null);

    assertThat(Montador.montar(cartao)).isPresent();
  }

  @Test
  void dividaSemPlanoNaoEntraNaProjecao() {
    var divida = new DividaCad("p", "Davi", "Sicredi", CEM, null, null, null, null);

    assertThat(Montador.montar(divida)).isEmpty();
  }

  @Test
  void camposObrigatoriosAusentesViramErroDeValidacao() {
    var pagamento = List.of(new Pagamento(5, CEM));
    var invalidos =
        List.<ItemCadastro>of(
            new DespesaCad("d", "Davi", " ", 10, CEM, false, "2027-01"),
            new DespesaCad("d", "Davi", "Aluguel", 10, CEM, false, null),
            new DespesaCad("d", "Davi", "Aluguel", 10, null, false, "2027-01"),
            new DespesaCad("d", "Davi", "Aluguel", 32, CEM, false, "2027-01"),
            receita(null, "2027-01", pagamento),
            receita("SALARIO", "2027-01", List.of()),
            receita("SALARIO", null, pagamento),
            new AcordoCad("a", "Davi", "Rafha", CEM, 5, 0, null, 10),
            new DividaCad("p", "Davi", "Faculdade", CEM, null, CEM, null, 15),
            new DividaCad("p", "Davi", "Faculdade", CEM, null, CEM, "2027-01", null),
            new DividaCad("p", "Davi", "Faculdade", BigDecimal.ZERO, null, null, null, null),
            new CartaoCad(
                "c", "Davi", "Nubank", 4, 11, List.of(new Compra(null, "TV", CEM, 2, null))));

    for (var item : invalidos) {
      assertThatThrownBy(() -> Montador.montar(item))
          .as(item.toString())
          .isInstanceOf(IllegalArgumentException.class);
    }
  }
}
