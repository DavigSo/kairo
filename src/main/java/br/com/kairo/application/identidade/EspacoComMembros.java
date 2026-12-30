package br.com.kairo.application.identidade;

import br.com.kairo.application.port.UsuarioRepositorio;
import br.com.kairo.domain.identidade.Espaco;
import br.com.kairo.domain.identidade.Papel;
import br.com.kairo.domain.identidade.Usuario;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Espaço com os dados de quem participa, pronto para exibir. */
public record EspacoComMembros(Espaco espaco, List<Participante> participantes) {

  public record Participante(Usuario usuario, Papel papel) {}

  public static List<EspacoComMembros> de(List<Espaco> espacos, UsuarioRepositorio usuarios) {
    var ids = espacos.stream().flatMap(e -> e.membros().stream()).map(m -> m.usuarioId()).toList();
    Map<String, Usuario> porId =
        usuarios.porIds(ids).stream().collect(Collectors.toMap(Usuario::id, u -> u));
    return espacos.stream()
        .map(
            e ->
                new EspacoComMembros(
                    e,
                    e.membros().stream()
                        .filter(m -> porId.containsKey(m.usuarioId()))
                        .map(m -> new Participante(porId.get(m.usuarioId()), m.papel()))
                        .toList()))
        .toList();
  }
}
