package br.com.kairo.application.identidade;

import br.com.kairo.application.port.EmissorDeToken;
import br.com.kairo.application.port.SenhaHasher;
import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Email;
import br.com.kairo.domain.identidade.Espaco;
import br.com.kairo.domain.identidade.Usuario;
import java.util.UUID;

public class CadastrarUsuario {

  public static final int SENHA_MINIMA = 8;
  // BCrypt ignora o que passa de 72 bytes; recusamos em vez de truncar em silêncio.
  public static final int SENHA_MAXIMA = 72;

  private final UsuarioRepositorio usuarios;
  private final SenhaHasher hasher;
  private final EmissorDeToken emissor;

  public CadastrarUsuario(UsuarioRepositorio usuarios, SenhaHasher hasher, EmissorDeToken emissor) {
    this.usuarios = usuarios;
    this.hasher = hasher;
    this.emissor = emissor;
  }

  public Sessao executar(String nome, String email, String senha) {
    if (senha == null
        || senha.length() < SENHA_MINIMA
        || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > SENHA_MAXIMA) {
      throw new IllegalArgumentException("Senha deve ter de 8 a 72 caracteres");
    }
    var emailValido = Email.de(email);
    if (usuarios.porEmail(emailValido).isPresent()) {
      throw new EmailJaCadastradoException();
    }
    var usuario = new Usuario(UUID.randomUUID().toString(), nome, emailValido);
    var pessoal = Espaco.pessoal(UUID.randomUUID().toString(), usuario.id());
    usuarios.cadastrar(usuario, hasher.hash(senha), pessoal);
    return new Sessao(usuario, emissor.emitir(usuario));
  }
}
