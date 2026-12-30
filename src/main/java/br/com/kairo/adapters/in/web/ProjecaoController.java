package br.com.kairo.adapters.in.web;

import br.com.kairo.application.ConsultarProjecao;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projecao")
class ProjecaoController {

  private final ConsultarProjecao consultarProjecao;

  ProjecaoController(ConsultarProjecao consultarProjecao) {
    this.consultarProjecao = consultarProjecao;
  }

  @GetMapping
  ProjecaoResponse projetar(@RequestParam(defaultValue = "13") int meses) {
    return ProjecaoResponse.de(consultarProjecao.executar(meses));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  void parametroInvalido() {}
}
