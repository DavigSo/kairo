package br.com.kairo.application.port;

import br.com.kairo.domain.identidade.Email;
import br.com.kairo.domain.identidade.Espaco;
import br.com.kairo.domain.identidade.Usuario;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio {

  record UsuarioCadastrado(Usuario usuario, String senhaHash) {}

  /** Grava o usuário e o espaço pessoal juntos, ou nenhum dos dois. */
  void cadastrar(Usuario usuario, String senhaHash, Espaco espacoPessoal);

  Optional<UsuarioCadastrado> porEmail(Email email);

  List<Usuario> porIds(Collection<String> ids);
}
