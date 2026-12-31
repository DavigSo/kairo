package br.com.kairo.application.port;

import br.com.kairo.application.cadastro.ItemCadastro;
import br.com.kairo.domain.jornada.MarcoDeReserva;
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

  /** Grava todos os itens e a reserva numa única transação: ou entra tudo, ou nada. */
  void importar(String espacoId, List<ItemCadastro> itens, Money reserva);

  /** Vazio quando o espaço não configurou marcos. */
  List<MarcoDeReserva> marcos(String espacoId);

  void definirMarcos(String espacoId, List<MarcoDeReserva> marcos);
}
