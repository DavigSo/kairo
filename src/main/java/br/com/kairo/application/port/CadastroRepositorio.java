package br.com.kairo.application.port;

import br.com.kairo.application.cadastro.ItemCadastro;
import br.com.kairo.domain.shared.Money;
import java.util.List;
import java.util.Optional;

public interface CadastroRepositorio {

  List<ItemCadastro> listar(String espacoId);

  Optional<ItemCadastro> porId(String espacoId, String itemId);

  /** Cria ou substitui; falha se o id pertence a outro espaço. */
  void salvar(String espacoId, ItemCadastro item);

  boolean remover(String espacoId, String itemId);

  Money reserva(String espacoId);

  void definirReserva(String espacoId, Money valor);
}
