package br.com.kairo.adapters.out.persistence;

import br.com.kairo.domain.identidade.TipoEspaco;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "espaco")
class EspacoJpa {

  @Id
  @Column(length = 36)
  String id;

  @Column(nullable = false, length = 80)
  String nome;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  TipoEspaco tipo;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "espaco_membro", joinColumns = @JoinColumn(name = "espaco_id"))
  List<MembroJpa> membros = new ArrayList<>();

  protected EspacoJpa() {}

  EspacoJpa(String id, String nome, TipoEspaco tipo, List<MembroJpa> membros) {
    this.id = id;
    this.nome = nome;
    this.tipo = tipo;
    this.membros = new ArrayList<>(membros);
  }
}
