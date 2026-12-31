package br.com.kairo.adapters.in.web;

import br.com.kairo.application.ConsultarProjecao;
import java.time.Clock;
import java.time.LocalDate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos/{espacoId}/projecao")
class ProjecaoController {

  private final ConsultarProjecao consultarProjecao;
  private final Clock relogio;

  ProjecaoController(ConsultarProjecao consultarProjecao, Clock relogio) {
    this.consultarProjecao = consultarProjecao;
    this.relogio = relogio;
  }

  @GetMapping
  ProjecaoResponse projetar(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @RequestParam(defaultValue = "13") int meses) {
    return ProjecaoResponse.de(
        consultarProjecao.executar(jwt.getSubject(), espacoId, meses), LocalDate.now(relogio));
  }
}
