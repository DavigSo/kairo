package br.com.kairo.adapters.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface UsuarioJpaRepository extends JpaRepository<UsuarioJpa, String> {

  Optional<UsuarioJpa> findByEmail(String email);

  List<UsuarioJpa> findByIdIn(Collection<String> ids);
}
