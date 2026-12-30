package br.com.kairo.adapters.out.persistence;

import br.com.kairo.application.cadastro.ItemCadastro;
import br.com.kairo.application.cadastro.ItemCadastro.AcordoCad;
import br.com.kairo.application.cadastro.ItemCadastro.CartaoCad;
import br.com.kairo.application.cadastro.ItemCadastro.DespesaCad;
import br.com.kairo.application.cadastro.ItemCadastro.DividaCad;
import br.com.kairo.application.cadastro.ItemCadastro.ReceitaCad;
import br.com.kairo.application.port.CadastroRepositorio;
import br.com.kairo.domain.shared.Money;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
class CadastroJpaAdapter implements CadastroRepositorio {

  private static final Map<String, Class<? extends ItemCadastro>> CLASSES =
      Map.of(
          "receita", ReceitaCad.class,
          "despesa", DespesaCad.class,
          "cartao", CartaoCad.class,
          "acordo", AcordoCad.class,
          "divida", DividaCad.class);

  private final CadastroItemJpaRepository itens;
  private final ReservaJpaRepository reservas;
  private final ObjectMapper json;

  CadastroJpaAdapter(
      CadastroItemJpaRepository itens, ReservaJpaRepository reservas, ObjectMapper json) {
    this.itens = itens;
    this.reservas = reservas;
    this.json = json;
  }

  @Override
  @Transactional(readOnly = true)
  public List<ItemCadastro> listar(String espacoId) {
    return itens.findByEspacoId(espacoId).stream().map(this::ler).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ItemCadastro> porId(String espacoId, String itemId) {
    return itens.findById(itemId).filter(i -> i.espacoId.equals(espacoId)).map(this::ler);
  }

  @Override
  public void salvar(String espacoId, ItemCadastro item) {
    itens
        .findById(item.id())
        .filter(existente -> !existente.espacoId.equals(espacoId))
        .ifPresent(
            outro -> {
              throw new IllegalArgumentException("id já usado");
            });
    itens.save(new CadastroItemJpa(item.id(), espacoId, item.tipo(), escrever(item)));
  }

  @Override
  public boolean remover(String espacoId, String itemId) {
    return itens.deleteByIdAndEspacoId(itemId, espacoId) > 0;
  }

  @Override
  @Transactional(readOnly = true)
  public Money reserva(String espacoId) {
    return reservas.findById(espacoId).map(r -> Money.de(r.valor)).orElse(Money.ZERO);
  }

  @Override
  public void definirReserva(String espacoId, Money valor) {
    reservas.save(new ReservaJpa(espacoId, valor.valor()));
  }

  private ItemCadastro ler(CadastroItemJpa linha) {
    try {
      return json.readValue(linha.dados, CLASSES.get(linha.tipo));
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("item de cadastro corrompido: " + linha.id, e);
    }
  }

  private String escrever(ItemCadastro item) {
    try {
      return json.writeValueAsString(item);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException(e);
    }
  }
}
