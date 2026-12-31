package br.com.kairo.adapters.in.web;

import br.com.kairo.application.cadastro.GerenciarCadastro;
import br.com.kairo.application.cadastro.ItemCadastro;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Só no perfil local: carrega ./data/seed-cadastro.json (fora do git) num espaço ainda vazio. */
@RestController
@Profile("local")
@RequestMapping("/api/espacos/{espacoId}/cadastro/importar-local")
class CadastroLocalController {

  private static final Path ARQUIVO = Path.of("data", "seed-cadastro.json");

  private static final Map<String, Class<? extends ItemCadastro>> TIPOS =
      Map.of(
          "receitas", ItemCadastro.ReceitaCad.class,
          "despesas", ItemCadastro.DespesaCad.class,
          "cartoes", ItemCadastro.CartaoCad.class,
          "acordos", ItemCadastro.AcordoCad.class,
          "dividas", ItemCadastro.DividaCad.class);

  private final GerenciarCadastro gerenciar;
  private final ObjectMapper json;

  CadastroLocalController(GerenciarCadastro gerenciar, ObjectMapper json) {
    this.gerenciar = gerenciar;
    this.json = json;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void importar(@AuthenticationPrincipal Jwt jwt, @PathVariable String espacoId)
      throws IOException {
    if (!gerenciar.listar(jwt.getSubject(), espacoId).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT);
    }
    if (!Files.exists(ARQUIVO)) {
      throw new IllegalArgumentException("arquivo local de dados não encontrado");
    }
    JsonNode raiz = json.readTree(Files.readString(ARQUIVO));
    List<ItemCadastro> itens = new ArrayList<>();
    for (var tipo : TIPOS.entrySet()) {
      for (JsonNode no : raiz.path(tipo.getKey())) {
        itens.add(json.treeToValue(no, tipo.getValue()));
      }
    }
    var reserva = raiz.has("reserva") ? new BigDecimal(raiz.get("reserva").asText()) : null;
    gerenciar.importar(jwt.getSubject(), espacoId, itens, reserva);
  }
}
