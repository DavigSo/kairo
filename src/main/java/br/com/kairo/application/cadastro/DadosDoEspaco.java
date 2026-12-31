package br.com.kairo.application.cadastro;

import br.com.kairo.application.cadastro.ItemCadastro.DividaCad;
import br.com.kairo.application.identidade.AcessoAoEspaco;
import br.com.kairo.application.identidade.NaoEncontradoException;
import br.com.kairo.application.port.CadastroRepositorio;
import br.com.kairo.domain.jornada.MarcoDeReserva;
import br.com.kairo.domain.projecao.FonteDeMovimentos;
import br.com.kairo.domain.shared.Money;
import java.util.List;

/** Fontes de movimentos e reserva de um espaço, já com a checagem de acesso. */
public class DadosDoEspaco {

  private final CadastroRepositorio cadastro;
  private final AcessoAoEspaco acesso;

  public DadosDoEspaco(CadastroRepositorio cadastro, AcessoAoEspaco acesso) {
    this.cadastro = cadastro;
    this.acesso = acesso;
  }

  public List<FonteDeMovimentos> fontes(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.listar(espacoId).stream()
        .flatMap(item -> Montador.montar(item).stream())
        .toList();
  }

  public List<FonteDeMovimentos> fontesSem(String usuarioId, String espacoId, String itemId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.listar(espacoId).stream()
        .filter(item -> !item.id().equals(itemId))
        .flatMap(item -> Montador.montar(item).stream())
        .toList();
  }

  public DividaCad divida(String usuarioId, String espacoId, String dividaId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro
        .porId(espacoId, dividaId)
        .filter(DividaCad.class::isInstance)
        .map(DividaCad.class::cast)
        .orElseThrow(() -> new NaoEncontradoException("Dívida não encontrada"));
  }

  public Money reserva(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.reserva(espacoId);
  }

  public List<MarcoDeReserva> marcos(String usuarioId, String espacoId) {
    acesso.exigir(usuarioId, espacoId);
    return cadastro.marcos(espacoId);
  }
}
