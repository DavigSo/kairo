package br.com.kairo.adapters.in.web;

import br.com.kairo.application.identidade.AdicionarMembro;
import br.com.kairo.application.identidade.CriarEspaco;
import br.com.kairo.application.identidade.EspacoComMembros;
import br.com.kairo.application.identidade.ListarEspacos;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/espacos")
class EspacosController {

  record NovoEspacoRequest(String nome) {}

  record NovoMembroRequest(String email) {}

  record ParticipanteResponse(String id, String nome, String email, String papel) {}

  record EspacoResponse(
      String id,
      String nome,
      String tipo,
      String papel,
      List<ParticipanteResponse> participantes) {}

  private final ListarEspacos listarEspacos;
  private final CriarEspaco criarEspaco;
  private final AdicionarMembro adicionarMembro;

  EspacosController(
      ListarEspacos listarEspacos, CriarEspaco criarEspaco, AdicionarMembro adicionarMembro) {
    this.listarEspacos = listarEspacos;
    this.criarEspaco = criarEspaco;
    this.adicionarMembro = adicionarMembro;
  }

  @GetMapping
  List<EspacoResponse> listar(@AuthenticationPrincipal Jwt jwt) {
    return listarEspacos.executar(jwt.getSubject()).stream()
        .map(e -> de(e, jwt.getSubject()))
        .toList();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  EspacoResponse criar(@AuthenticationPrincipal Jwt jwt, @RequestBody NovoEspacoRequest pedido) {
    return de(criarEspaco.executar(jwt.getSubject(), pedido.nome()), jwt.getSubject());
  }

  @PostMapping("/{id}/membros")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void adicionarMembro(
      @AuthenticationPrincipal Jwt jwt,
      @PathVariable String id,
      @RequestBody NovoMembroRequest pedido) {
    adicionarMembro.executar(jwt.getSubject(), id, pedido.email());
  }

  private static EspacoResponse de(EspacoComMembros e, String usuarioId) {
    var participantes =
        e.participantes().stream()
            .map(
                p ->
                    new ParticipanteResponse(
                        p.usuario().id(),
                        p.usuario().nome(),
                        p.usuario().email().valor(),
                        p.papel().name()))
            .toList();
    String papel =
        e.espaco().papelDe(usuarioId).map(Enum::name).orElseThrow(IllegalStateException::new);
    return new EspacoResponse(
        e.espaco().id(), e.espaco().nome(), e.espaco().tipo().name(), papel, participantes);
  }
}
