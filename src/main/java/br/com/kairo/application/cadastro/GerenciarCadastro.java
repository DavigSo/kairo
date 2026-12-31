package br.com.kairo.application.cadastro;

import br.com.kairo.application.identidade.AcessoAoEspaco;
import br.com.kairo.application.identidade.NaoEncontradoException;
import br.com.kairo.application.port.CadastroRepositorio;
import br.com.kairo.domain.jornada.MarcoDeReserva;
import br.com.kairo.domain.shared.Money;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class GerenciarCadastro {

  private final CadastroRepositorio cadastro;
  private final AcessoAoEspaco acesso;

  public GerenciarCadastro(CadastroRepositorio cadastro, AcessoAoEspaco acesso) {
    this.cadastro = cadastro;
    this.acesso = acesso;
  }

  public List<ItemCadastro> listar(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.listar(espacoId);
  }

  public ItemCadastro criar(String usuarioId, String espacoId, ItemCadastro item) {
    acesso.exigir(usuarioId, espacoId);
    var novo = item.comId(UUID.randomUUID().toString());
    Montador.montar(novo);
    cadastro.salvar(espacoId, novo);
    return novo;
  }

  public ItemCadastro atualizar(
      String usuarioId, String espacoId, String itemId, ItemCadastro item) {
    acesso.exigir(usuarioId, espacoId);
    var existente =
        cadastro
            .porId(espacoId, itemId)
            .filter(e -> e.tipo().equals(item.tipo()))
            .orElseThrow(() -> new NaoEncontradoException("Item não encontrado"));
    var atualizado = item.comId(existente.id());
    Montador.montar(atualizado);
    cadastro.salvar(espacoId, atualizado);
    return atualizado;
  }

  public void remover(String usuarioId, String espacoId, String itemId) {
    acesso.exigir(usuarioId, espacoId);
    if (!cadastro.remover(espacoId, itemId)) {
      throw new NaoEncontradoException("Item não encontrado");
    }
  }

  /** Valida todos os itens antes de gravar; qualquer erro não grava nada. */
  public void importar(
      String usuarioId, String espacoId, List<ItemCadastro> itens, BigDecimal reserva) {
    acesso.exigir(usuarioId, espacoId);
    var novos = itens.stream().map(i -> i.comId(UUID.randomUUID().toString())).toList();
    novos.forEach(Montador::montar);
    var valor = reserva == null ? Money.ZERO : Money.de(reserva);
    if (valor.ehNegativo()) {
      throw new IllegalArgumentException("a reserva não pode ser negativa");
    }
    cadastro.importar(espacoId, novos, valor);
  }

  public Money reserva(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.reserva(espacoId);
  }

  public void definirReserva(String usuarioId, String espacoId, BigDecimal valor) {
    acesso.exigir(usuarioId, espacoId);
    var dinheiro = Money.de(valor);
    if (dinheiro.ehNegativo()) {
      throw new IllegalArgumentException("a reserva não pode ser negativa");
    }
    cadastro.definirReserva(espacoId, dinheiro);
  }

  public List<MarcoDeReserva> marcos(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.marcos(espacoId);
  }

  public void definirMarcos(String usuarioId, String espacoId, List<MarcoDeReserva> marcos) {
    acesso.exigir(usuarioId, espacoId);
    var prazos = marcos.stream().map(MarcoDeReserva::ate).distinct().count();
    if (prazos != marcos.size()) {
      throw new IllegalArgumentException("cada marco deve ter um prazo diferente");
    }
    cadastro.definirMarcos(
        espacoId, marcos.stream().sorted(Comparator.comparing(MarcoDeReserva::ate)).toList());
  }
}
