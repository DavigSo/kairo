package br.com.kairo.adapters.out.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface CadastroItemJpaRepository extends JpaRepository<CadastroItemJpa, String> {

  List<CadastroItemJpa> findByEspacoId(String espacoId);

  long deleteByIdAndEspacoId(String id, String espacoId);
}
