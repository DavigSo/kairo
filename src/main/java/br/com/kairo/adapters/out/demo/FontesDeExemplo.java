package br.com.kairo.adapters.out.demo;

import br.com.kairo.application.port.FontesDeMovimentosPort;
import br.com.kairo.application.port.ReservaPort;
import br.com.kairo.domain.acordo.AcordoParcelado;
import br.com.kairo.domain.cartao.Cartao;
import br.com.kairo.domain.cartao.CompraParcelada;
import br.com.kairo.domain.despesa.DespesaFixa;
import br.com.kairo.domain.divida.Divida;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.receita.PagamentoPrevisto;
import br.com.kairo.domain.receita.Receita;
import br.com.kairo.domain.receita.TipoReceita;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Dados fictícios, relativos ao mês corrente, para ver a Home viva até existir persistência. */
@Component
@Profile("local")
class FontesDeExemplo implements FontesDeMovimentosPort, ReservaPort {

  private final Clock relogio;

  FontesDeExemplo(Clock relogio) {
    this.relogio = relogio;
  }

  @Override
  public Money reservaAtual() {
    return Money.de("1800.00");
  }

  @Override
  public List<FonteDeMovimentos> carregar() {
    Competencia hoje = Competencia.de(LocalDate.now(relogio));
    LocalDate inicioDoMes = hoje.valor().atDay(1);

    var salario =
        Receita.mensal(
            "r1",
            TipoReceita.SALARIO,
            "Salário",
            hoje,
            null,
            List.of(
                new PagamentoPrevisto(DiaDoMes.de(5), Money.de("6200.00")),
                new PagamentoPrevisto(DiaDoMes.de(20), Money.de("3000.00"))));

    var aluguel = DespesaFixa.fixa("d1", "Aluguel", DiaDoMes.de(15), Money.de("1800.00"), hoje);
    var mercado = DespesaFixa.fixa("d2", "Mercado", DiaDoMes.de(8), Money.de("1500.00"), hoje);
    var energia =
        DespesaFixa.variavel(
            "d3",
            "Energia",
            DiaDoMes.de(12),
            Money.de("250.00"),
            hoje,
            Map.of(
                hoje.anterior(), Money.de("210.00"),
                hoje.menos(2), Money.de("260.00"),
                hoje.menos(3), Money.de("240.00")));
    var internet = DespesaFixa.fixa("d4", "Internet", DiaDoMes.de(20), Money.de("120.00"), hoje);

    var nubank =
        new Cartao("c1", "Nubank", DiaDoMes.de(25), DiaDoMes.de(2), null)
            .comCompra(
                new CompraParcelada(
                    "cp1",
                    "Notebook",
                    Money.de("4800.00"),
                    10,
                    inicioDoMes.minusMonths(1).withDayOfMonth(10)))
            .comCompra(
                new CompraParcelada(
                    "cp2", "Celular", Money.de("2400.00"), 6, inicioDoMes.withDayOfMonth(5)))
            .comCompra(
                new CompraParcelada(
                    "cp3", "Compras do mês", Money.de("900.00"), 1, inicioDoMes.withDayOfMonth(3)));

    var rafha =
        new AcordoParcelado(
            "a1", "Rafha", Money.de("900.00"), 12, 2, hoje.proxima(), DiaDoMes.de(10));
    var noaldo =
        new AcordoParcelado(
            "a2", "Noaldo", Money.de("1100.00"), 8, 0, hoje.proxima(), DiaDoMes.de(12));
    var banco = new AcordoParcelado("a3", "Banco", Money.de("500.00"), 6, 0, hoje, DiaDoMes.de(18));

    var emprestimo =
        new Divida(
            "dv1",
            "Empréstimo pessoal",
            Money.de("6000.00"),
            Percentual.de("3.5"),
            Money.de("700.00"),
            hoje.proxima(),
            DiaDoMes.de(7));

    return List.of(
        salario, aluguel, mercado, energia, internet, nubank, rafha, noaldo, banco, emprestimo);
  }
}
