package br.com.kairo.adapters.in.web;

import br.com.kairo.application.cadastro.GerenciarCadastro;
import br.com.kairo.application.cadastro.ItemCadastro;
import br.com.kairo.application.cadastro.ItemCadastro.AcordoCad;
import br.com.kairo.application.cadastro.ItemCadastro.CartaoCad;
import br.com.kairo.application.cadastro.ItemCadastro.DespesaCad;
import br.com.kairo.application.cadastro.ItemCadastro.DividaCad;
import br.com.kairo.application.cadastro.ItemCadastro.ReceitaCad;
import br.com.kairo.domain.jornada.MarcoDeReserva;
import br.com.kairo.domain.shared.Competencia;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos/{espacoId}/cadastro")
class CadastroController {

  private static final Map<String, Class<? extends ItemCadastro>> TIPOS =
      Map.of(
          "receitas", ReceitaCad.class,
          "despesas", DespesaCad.class,
          "cartoes", CartaoCad.class,
          "acordos", AcordoCad.class,
          "dividas", DividaCad.class);

  record CadastroResponse(
      List<ItemCadastro> receitas,
      List<ItemCadastro> despesas,
      List<ItemCadastro> cartoes,
      List<ItemCadastro> acordos,
      List<ItemCadastro> dividas,
      BigDecimal reserva) {}

  record ReservaRequest(BigDecimal valor) {}

  record MarcoDto(String ate, int salarios) {}

  record MarcosRequest(List<MarcoDto> marcos) {}

  private final GerenciarCadastro gerenciar;
  private final ObjectMapper json;

  CadastroController(GerenciarCadastro gerenciar, ObjectMapper json) {
    this.gerenciar = gerenciar;
    this.json = json;
  }

  @GetMapping
  CadastroResponse listar(@AuthenticationPrincipal Jwt jwt, @PathVariable String espacoId) {
    var itens = gerenciar.listar(jwt.getSubject(), espacoId);
    return new CadastroResponse(
        doTipo(itens, "receita"),
        doTipo(itens, "despesa"),
        doTipo(itens, "cartao"),
        doTipo(itens, "acordo"),
        doTipo(itens, "divida"),
        gerenciar.reserva(jwt.getSubject(), espacoId).valor());
  }

  @PostMapping("/{tipo}")
  @ResponseStatus(HttpStatus.CREATED)
  ItemCadastro criar(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @PathVariable String tipo,
      @RequestBody Map<String, Object> corpo) {
    return gerenciar.criar(jwt.getSubject(), espacoId, item(tipo, corpo));
  }

  @PutMapping("/{tipo}/{itemId}")
  ItemCadastro atualizar(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @PathVariable String tipo,
      @PathVariable String itemId,
      @RequestBody Map<String, Object> corpo) {
    return gerenciar.atualizar(jwt.getSubject(), espacoId, itemId, item(tipo, corpo));
  }

  @DeleteMapping("/{tipo}/{itemId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void remover(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @PathVariable String tipo,
      @PathVariable String itemId) {
    classe(tipo);
    gerenciar.remover(jwt.getSubject(), espacoId, itemId);
  }

  @PutMapping("/reserva")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void definirReserva(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @RequestBody ReservaRequest pedido) {
    gerenciar.definirReserva(jwt.getSubject(), espacoId, pedido.valor());
  }

  @GetMapping("/reserva/marcos")
  MarcosRequest marcos(@AuthenticationPrincipal Jwt jwt, @PathVariable String espacoId) {
    return new MarcosRequest(
        gerenciar.marcos(jwt.getSubject(), espacoId).stream()
            .map(m -> new MarcoDto(m.ate().toString(), m.salarios()))
            .toList());
  }

  @PutMapping("/reserva/marcos")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void definirMarcos(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String espacoId,
      @RequestBody MarcosRequest pedido) {
    gerenciar.definirMarcos(
        jwt.getSubject(),
        espacoId,
        pedido.marcos().stream()
            .map(m -> new MarcoDeReserva(Competencia.de(m.ate()), m.salarios()))
            .toList());
  }

  private ItemCadastro item(String tipo, Map<String, Object> corpo) {
    return json.convertValue(corpo, classe(tipo));
  }

  private static Class<? extends ItemCadastro> classe(String tipo) {
    var classe = TIPOS.get(tipo);
    if (classe == null) {
      throw new IllegalArgumentException("tipo desconhecido");
    }
    return classe;
  }

  private static List<ItemCadastro> doTipo(List<ItemCadastro> itens, String tipo) {
    return itens.stream().filter(i -> i.tipo().equals(tipo)).toList();
  }
}
