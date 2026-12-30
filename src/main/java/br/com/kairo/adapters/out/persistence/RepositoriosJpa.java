package br.com.kairo.adapters.out.persistence;

import br.com.kairo.application.identidade.EmailJaCadastradoException;
import br.com.kairo.application.port.EspacoRepositorio;
import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Email;
import br.com.kairo.domain.identidade.Espaco;
import br.com.kairo.domain.identidade.Membro;
import br.com.kairo.domain.identidade.Usuario;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
class RepositoriosJpa implements UsuarioRepositorio, EspacoRepositorio {

  private final UsuarioJpaRepository usuarios;
  private final EspacoJpaRepository espacos;

  RepositoriosJpa(UsuarioJpaRepository usuarios, EspacoJpaRepository espacos) {
    this.usuarios = usuarios;
    this.espacos = espacos;
  }

  @Override
  @Transactional
  public void cadastrar(Usuario usuario, String senhaHash, Espaco espacoPessoal) {
    try {
      usuarios.saveAndFlush(
          new UsuarioJpa(usuario.id(), usuario.nome(), usuario.email().valor(), senhaHash));
    } catch (DataIntegrityViolationException e) {
      throw new EmailJaCadastradoException();
    }
    espacos.save(paraJpa(espacoPessoal));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<UsuarioCadastrado> porEmail(Email email) {
    return usuarios
        .findByEmail(email.valor())
        .map(u -> new UsuarioCadastrado(paraDominio(u), u.senhaHash));
  }

  @Override
  @Transactional(readOnly = true)
  public List<Usuario> porIds(Collection<String> ids) {
    return usuarios.findByIdIn(ids).stream().map(RepositoriosJpa::paraDominio).toList();
  }

  @Override
  @Transactional
  public void salvar(Espaco espaco) {
    espacos.saveAndFlush(paraJpa(espaco));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Espaco> porId(String id) {
    return espacos.findById(id).map(RepositoriosJpa::paraDominio);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Espaco> doUsuario(String usuarioId) {
    return espacos.doUsuario(usuarioId).stream().map(RepositoriosJpa::paraDominio).toList();
  }

  private static Usuario paraDominio(UsuarioJpa u) {
    return new Usuario(u.id, u.nome, Email.de(u.email));
  }

  private static EspacoJpa paraJpa(Espaco e) {
    return new EspacoJpa(
        e.id(),
        e.nome(),
        e.tipo(),
        e.membros().stream().map(m -> new MembroJpa(m.usuarioId(), m.papel())).toList());
  }

  private static Espaco paraDominio(EspacoJpa e) {
    return new Espaco(
        e.id,
        e.nome,
        e.tipo,
        e.membros.stream().map(m -> new Membro(m.usuarioId, m.papel)).toList());
  }
}
