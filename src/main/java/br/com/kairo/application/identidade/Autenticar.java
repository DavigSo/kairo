package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EmissorDeToken;
import br.com.kairo.application.port.SenhaHasher;
import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Email;

public class Autenticar {

  // Hash de uma senha qualquer: mantém o tempo de resposta igual quando o e-mail não existe.
  private final String hashFicticio;

  private final UsuarioRepositorio usuarios;
  private final SenhaHasher hasher;
  private final EmissorDeToken emissor;

  public Autenticar(UsuarioRepositorio usuarios, SenhaHasher hasher, EmissorDeToken emissor) {
    this.usuarios = usuarios;
    this.hasher = hasher;
    this.emissor = emissor;
    this.hashFicticio = hasher.hash("senha-ficticia-para-tempo-constante");
  }

  public Sessao executar(String email, String senha) {
    Email emailValido;
    try {
      emailValido = Email.de(email);
    } catch (IllegalArgumentException e) {
      throw new CredenciaisInvalidasException();
    }
    var cadastrado = usuarios.porEmail(emailValido);
    boolean confere =
        hasher.confere(
            senha == null ? "" : senha,
            cadastrado.map(UsuarioRepositorio.UsuarioCadastrado::senhaHash).orElse(hashFicticio));
    if (cadastrado.isEmpty() || !confere) {
      throw new CredenciaisInvalidasException();
    }
    var usuario = cadastrado.get().usuario();
    return new Sessao(usuario, emissor.emitir(usuario));
  }
}
