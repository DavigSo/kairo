package br.com.kairo.adapters.in.web;

import br.com.kairo.application.ConsultarJornada;
import br.com.kairo.domain.jornada.Jornada;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos/{espacoId}/jornada")
class JornadaController {

  /** Datas nulas: ainda não alcançadas dentro do horizonte de 5 anos. */
  record MetaResponse(String ate, int salarios, BigDecimal valor, boolean atingida) {}

  record JornadaResponse(
      String etapa,
      String dataSemDividas,
      BigDecimal reservaAtual,
      BigDecimal reservaMeta,
      String reservaEstimativa,
      List<MetaResponse> metas) {}

  private final ConsultarJornada consultarJornada;

  JornadaController(ConsultarJornada consultarJornada) {
    this.consultarJornada = consultarJornada;
  }

  @GetMapping
  JornadaResponse jornada(@AuthenticationPrincipal Jwt jwt, @PathVariable String espacoId) {
    Jornada j = consultarJornada.executar(jwt.getSubject(), espacoId);
    return new JornadaResponse(
        j.etapa().name(),
        j.dataSemDividas().map(Object::toString).orElse(null),
        j.reservaAtual().valor(),
        j.reservaMeta().valor(),
        j.reservaEstimativa().map(Object::toString).orElse(null),
        j.metas().stream()
            .map(
                m ->
                    new MetaResponse(
                        m.marco().ate().toString(),
                        m.marco().salarios(),
                        m.valor().valor(),
                        m.atingido()))
            .toList());
  }
}
