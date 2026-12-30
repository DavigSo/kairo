package br.com.kairo.adapters.out.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface EspacoJpaRepository extends JpaRepository<EspacoJpa, String> {

  @Query("select distinct e from EspacoJpa e join e.membros m where m.usuarioId = :usuarioId")
  List<EspacoJpa> doUsuario(@Param("usuarioId") String usuarioId);
}
