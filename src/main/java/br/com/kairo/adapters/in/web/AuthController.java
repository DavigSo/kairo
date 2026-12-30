package br.com.kairo.adapters.in.web;

import br.com.kairo.application.identidade.Autenticar;
import br.com.kairo.application.identidade.CadastrarUsuario;
import br.com.kairo.application.identidade.Sessao;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
class AuthController {

  // Sem Bean Validation de propósito: o domínio valida, e assim a senha nunca vai para o log.
  record CadastroRequest(String nome, String email, String senha) {}

  record LoginRequest(String email, String senha) {}

  record UsuarioResponse(String id, String nome, String email) {}

  record SessaoResponse(String token, UsuarioResponse usuario) {}

  private final CadastrarUsuario cadastrarUsuario;
  private final Autenticar autenticar;

  AuthController(CadastrarUsuario cadastrarUsuario, Autenticar autenticar) {
    this.cadastrarUsuario = cadastrarUsuario;
    this.autenticar = autenticar;
  }

  @PostMapping("/cadastro")
  @ResponseStatus(HttpStatus.CREATED)
  SessaoResponse cadastrar(@RequestBody CadastroRequest pedido) {
    return de(cadastrarUsuario.executar(pedido.nome(), pedido.email(), pedido.senha()));
  }

  @PostMapping("/login")
  SessaoResponse entrar(@RequestBody LoginRequest pedido) {
    return de(autenticar.executar(pedido.email(), pedido.senha()));
  }

  private static SessaoResponse de(Sessao sessao) {
    var u = sessao.usuario();
    return new SessaoResponse(
        sessao.token(), new UsuarioResponse(u.id(), u.nome(), u.email().valor()));
  }
}
