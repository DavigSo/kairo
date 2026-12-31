package br.com.kairo.adapters.in.web;

import br.com.kairo.application.SimularCompra;
import br.com.kairo.application.SimularRenegociacao;
import br.com.kairo.domain.consultor.CompraSimulada;
import br.com.kairo.domain.consultor.ImpactoNoMes;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.DiaDoMes;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos/{espacoId}/simulacoes")
class SimulacaoController {

  record CompraRequest(
      @NotBlank @Size(max = 80) String descricao,
      @NotNull @DecimalMin("0.01") @DecimalMax("100000000") BigDecimal valor,
      @Min(1) @Max(120) int parcelas,
      @DecimalMin("0") @DecimalMax("100") BigDecimal taxaMensal,
      @Pattern(regexp = "\\d{4}-\\d{2}") String primeiraParcelaEm) {}

  record ImpactoResponse(
      String competencia,
      String statusSem,
      String statusCom,
      BigDecimal saldoSem,
      BigDecimal saldoCom,
      BigDecimal comprometimentoParcelasCom) {}

  /** {@code adiamentoSemDividas}: meses a mais até ficar sem dívidas; nulo se não dá para medir. */
  record SimulacaoResponse(
      String veredito,
      BigDecimal totalPago,
      BigDecimal jurosTotais,
      Integer adiamentoSemDividas,
      List<ImpactoResponse> impactos) {}

  private final SimularCompra simularCompra;
  private final SimularRenegociacao simularRenegociacao;

  SimulacaoController(SimularCompra simularCompra, SimularRenegociacao simularRenegociacao) {
    this.simularCompra = simularCompra;
    this.simularRenegociacao = simularRenegociacao;
  }

  record RenegociacaoRequest(
      @NotBlank String dividaId,
      @DecimalMin("0") @DecimalMax("100") BigDecimal desconto,
      @DecimalMin("0") @DecimalMax("100000000") BigDecimal entrada,
      @Min(1) @Max(120) int parcelas,
      @DecimalMin("0") @DecimalMax("100") BigDecimal taxaMensal,
      @Pattern(regexp = "\\d{4}-\\d{2}") String mes) {}

  /** {@code economia} positiva: a proposta custa menos que o saldo atual. */
  record RenegociacaoResponse(
      BigDecimal saldoAtual,
      BigDecimal totalProposta,
      BigDecimal economia,
      BigDecimal valorParcela,
      Integer mudancaSemDividas,
      List<ImpactoResponse> impactos) {}

  @PostMapping("/renegociacao")
  RenegociacaoResponse renegociar(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @Valid @RequestBody RenegociacaoRequest pedido) {
    var proposta =
        new SimularRenegociacao.Proposta(
            pedido.desconto(),
            pedido.entrada(),
            pedido.parcelas(),
            pedido.taxaMensal(),
            pedido.mes() == null ? null : Competencia.de(pedido.mes()));
    var simulacao =
        simularRenegociacao.executar(jwt.getSubject(), espacoId, pedido.dividaId(), proposta);
    var r = simulacao.resultado();
    return new RenegociacaoResponse(
        r.saldoAtual().valor(),
        r.totalProposta().valor(),
        r.economia().valor(),
        r.valorParcela().valor(),
        simulacao.mudancaSemDividas().orElse(null),
        r.impactos().stream().map(SimulacaoController::de).toList());
  }

  @PostMapping("/compra")
  SimulacaoResponse simular(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @Valid @RequestBody CompraRequest pedido) {
    Competencia mes =
        pedido.primeiraParcelaEm() == null
            ? simularCompra.mesAtual()
            : Competencia.de(pedido.primeiraParcelaEm());
    var compra =
        new CompraSimulada(
            pedido.descricao(),
            Money.de(pedido.valor()),
            pedido.parcelas(),
            pedido.taxaMensal() == null ? Percentual.ZERO : new Percentual(pedido.taxaMensal()),
            mes,
            DiaDoMes.de(1));
    var simulacao = simularCompra.executar(jwt.getSubject(), espacoId, compra);
    var resultado = simulacao.resultado();
    return new SimulacaoResponse(
        resultado.veredito().name(),
        resultado.totalPago().valor(),
        resultado.jurosTotais().valor(),
        simulacao.adiamentoSemDividas().orElse(null),
        resultado.impactos().stream().map(SimulacaoController::de).toList());
  }

  private static ImpactoResponse de(ImpactoNoMes i) {
    return new ImpactoResponse(
        i.competencia().toString(),
        i.statusSem().name(),
        i.statusCom().name(),
        i.saldoSem().valor(),
        i.saldoCom().valor(),
        i.comprometimentoParcelasCom().map(Percentual::valor).orElse(null));
  }
}
