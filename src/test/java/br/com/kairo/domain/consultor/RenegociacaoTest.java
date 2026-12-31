package br.com.kairo.domain.consultor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.kairo.domain.despesa.DespesaFixa;
import br.com.kairo.domain.projecao.ClassificadorSaude;
import br.com.kairo.domain.projecao.ConfiguracaoSaude;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.projecao.MotorProjecao;
import br.com.kairo.domain.projecao.Natureza;
import br.com.kairo.domain.receita.PagamentoPrevisto;
import br.com.kairo.domain.receita.Receita;
import br.com.kairo.domain.receita.TipoReceita;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.List;
import org.junit.jupiter.api.Test;

class RenegociacaoTest {

  private static final Competencia JAN = Competencia.de(2027, 1);

  private static Renegociacao proposta(
      String saldo, int desconto, String entrada, int parcelas, int taxa) {
    return new Renegociacao(
        "Sicredi",
        Money.de(saldo),
        Percentual.de(desconto),
        Money.de(entrada),
        parcelas,
        Percentual.de(taxa),
        JAN,
        DiaDoMes.de(1));
  }

  @Test
  void descontoEEntradaReduzemOFinanciado() {
    var r = proposta("1000.00", 20, "200.00", 3, 0);

    assertThat(r.valorNegociado()).isEqualTo(Money.de("800.00"));
    assertThat(r.financiado()).isEqualTo(Money.de("600.00"));
    assertThat(r.valoresDasParcelas()).containsOnly(Money.de("200.00"));
    assertThat(r.totalPago()).isEqualTo(Money.de("800.00"));
    assertThat(r.economia()).isEqualTo(Money.de("200.00"));
  }

  @Test
  void entradaSaiNoMesEParcelasComecamNoSeguinte() {
    var r = proposta("1000.00", 20, "200.00", 3, 0);

    var entrada = r.movimentosEm(JAN).get(0);
    assertThat(entrada.natureza()).isEqualTo(Natureza.AVULSO);
    assertThat(entrada.valor()).isEqualTo(Money.de("200.00"));
    assertThat(r.movimentosEm(JAN.mais(1)).get(0).descricao()).contains("(1/3)");
    assertThat(r.movimentosEm(JAN.mais(3)).get(0).descricao()).contains("(3/3)");
    assertThat(r.movimentosEm(JAN.mais(4))).isEmpty();
    assertThat(r.movimentosEm(JAN.menos(1))).isEmpty();
  }

  @Test
  void semEntradaAPrimeiraParcelaSaiNoMes() {
    var r = proposta("900.00", 0, "0.00", 3, 0);

    assertThat(r.movimentosEm(JAN).get(0).natureza()).isEqualTo(Natureza.PARCELA_DIVIDA);
    assertThat(r.movimentosEm(JAN.mais(2))).hasSize(1);
    assertThat(r.movimentosEm(JAN.mais(3))).isEmpty();
  }

  @Test
  void comJurosAPropostaPodeCustarMaisQueOSaldo() {
    var r = proposta("1000.00", 0, "0.00", 12, 3);

    assertThat(r.totalPago().maiorQue(r.saldo())).isTrue();
    assertThat(r.economia().ehNegativo()).isTrue();
  }

  @Test
  void rejeitaPropostasInvalidas() {
    assertThatThrownBy(() -> proposta("0.00", 0, "0.00", 3, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> proposta("1000.00", 101, "0.00", 3, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> proposta("1000.00", 0, "-1.00", 3, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> proposta("1000.00", 0, "0.00", 0, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> proposta("1000.00", 50, "500.00", 3, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void consultorMostraOImpactoMesAMes() {
    List<FonteDeMovimentos> fontes =
        List.of(
            Receita.mensal(
                "r",
                TipoReceita.SALARIO,
                "Salário",
                JAN,
                null,
                List.of(new PagamentoPrevisto(DiaDoMes.de(5), Money.de("5000.00")))),
            DespesaFixa.fixa("f", "Contas", DiaDoMes.de(10), Money.de("2000.00"), JAN));
    var consultor = new ConsultorRenegociacao(new MotorProjecao(ClassificadorSaude.padrao()));

    var resultado =
        consultor.consultar(
            JAN,
            6,
            fontes,
            fontes,
            ConfiguracaoSaude.padrao(),
            proposta("1000.00", 20, "200.00", 3, 0));

    assertThat(resultado.economia()).isEqualTo(Money.de("200.00"));
    assertThat(resultado.valorParcela()).isEqualTo(Money.de("200.00"));
    assertThat(resultado.impactos()).hasSize(4);
    var janeiro = resultado.impactos().get(0);
    assertThat(janeiro.saldoSem().subtrair(janeiro.saldoCom())).isEqualTo(Money.de("200.00"));
  }
}
