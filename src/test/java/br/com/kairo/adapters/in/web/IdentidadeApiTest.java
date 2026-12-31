package br.com.kairo.adapters.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"local", "test"})
class IdentidadeApiTest {

  private static final String SENHA = "senha-segura-1";

  @Autowired private MockMvc mvc;
  @Autowired private ObjectMapper json;

  private ResultActions enviar(String url, String corpo, String token) throws Exception {
    var req = post(url).contentType(MediaType.APPLICATION_JSON).content(corpo);
    if (token != null) {
      req = req.header("Authorization", "Bearer " + token);
    }
    return mvc.perform(req);
  }

  private String email() {
    return UUID.randomUUID() + "@teste.com";
  }

  private JsonNode cadastrar(String nome, String email) throws Exception {
    var corpo = enviar("/api/auth/cadastro", dados(nome, email, SENHA), null);
    var resposta = corpo.andExpect(status().isCreated()).andReturn().getResponse();
    return json.readTree(resposta.getContentAsString());
  }

  private String dados(String nome, String email, String senha) {
    return "{\"nome\":\"%s\",\"email\":\"%s\",\"senha\":\"%s\"}".formatted(nome, email, senha);
  }

  @Test
  void rotasProtegidasExigemToken() throws Exception {
    mvc.perform(get("/api/espacos/x/projecao")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/espacos")).andExpect(status().isUnauthorized());
    mvc.perform(get("/api/espacos/x/projecao").header("Authorization", "Bearer lixo"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void contratoOpenApiEPublico() throws Exception {
    mvc.perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(
            org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath(
                    "$.paths['/api/espacos/{espacoId}/projecao']")
                .exists());
  }

  @Test
  void cadastraEUsaOTokenEmRotaProtegida() throws Exception {
    var sessao = cadastrar("Ana", email());
    var token = sessao.get("token").asText();

    mvc.perform(get("/api/espacos").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].tipo").value("PESSOAL"))
        .andExpect(jsonPath("$[0].papel").value("DONO"))
        .andExpect(jsonPath("$[0].participantes[0].nome").value("Ana"));
  }

  @Test
  void respostaNuncaDevolveASenha() throws Exception {
    var email = email();
    var resposta =
        enviar("/api/auth/cadastro", dados("Ana", email, SENHA), null)
            .andReturn()
            .getResponse()
            .getContentAsString();
    assertThat(resposta).doesNotContain(SENHA).doesNotContain("hash");
  }

  @Test
  void rejeitaCadastroInvalidoOuDuplicado() throws Exception {
    var email = email();
    enviar("/api/auth/cadastro", dados("Ana", "invalido", SENHA), null)
        .andExpect(status().isBadRequest());
    enviar("/api/auth/cadastro", dados("Ana", email, "curta"), null)
        .andExpect(status().isBadRequest());
    enviar("/api/auth/cadastro", dados(" ", email, SENHA), null).andExpect(status().isBadRequest());
    enviar("/api/auth/cadastro", "{}", null).andExpect(status().isBadRequest());

    cadastrar("Ana", email);
    enviar("/api/auth/cadastro", dados("Outra", email.toUpperCase(), SENHA), null)
        .andExpect(status().isConflict());
  }

  @Test
  void loginComSenhaCorretaDevolveToken() throws Exception {
    var email = email();
    cadastrar("Ana", email);

    enviar("/api/auth/login", "{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, SENHA), null)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andExpect(jsonPath("$.usuario.email").value(email));
  }

  @Test
  void loginFalhaDaMesmaFormaParaSenhaErradaOuUsuarioInexistente() throws Exception {
    var email = email();
    cadastrar("Ana", email);

    enviar("/api/auth/login", "{\"email\":\"%s\",\"senha\":\"errada-123\"}".formatted(email), null)
        .andExpect(status().isUnauthorized());
    enviar("/api/auth/login", "{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email(), SENHA), null)
        .andExpect(status().isUnauthorized());
    enviar("/api/auth/login", "{\"email\":\"nao-eh-email\",\"senha\":\"x\"}", null)
        .andExpect(status().isUnauthorized());
  }

  @Test
  void donoCriaEspacoECompartilhaComOutroUsuario() throws Exception {
    var emailBia = email();
    var ana = cadastrar("Ana", email()).get("token").asText();
    var bia = cadastrar("Bia", emailBia).get("token").asText();

    var criado =
        enviar("/api/espacos", "{\"nome\":\"Casa\"}", ana)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tipo").value("COMPARTILHADO"))
            .andReturn()
            .getResponse()
            .getContentAsString();
    var id = json.readTree(criado).get("id").asText();

    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"%s\"}".formatted(emailBia), ana)
        .andExpect(status().isNoContent());
    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"%s\"}".formatted(emailBia), ana)
        .andExpect(status().isConflict());

    mvc.perform(get("/api/espacos").header("Authorization", "Bearer " + bia))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[?(@.nome=='Casa')].papel").value("MEMBRO"));
  }

  @Test
  void restricoesDeAcessoAosEspacos() throws Exception {
    var emailBia = email();
    var ana = cadastrar("Ana", email()).get("token").asText();
    var bia = cadastrar("Bia", emailBia).get("token").asText();
    var cris = cadastrar("Cris", email()).get("token").asText();
    var id =
        json.readTree(
                enviar("/api/espacos", "{\"nome\":\"Casa\"}", ana)
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .get("id")
            .asText();
    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"%s\"}".formatted(emailBia), ana)
        .andExpect(status().isNoContent());

    // Membro não é dono; quem está fora nem fica sabendo que o espaço existe.
    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"x@y.com\"}", bia)
        .andExpect(status().isForbidden());
    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"x@y.com\"}", cris)
        .andExpect(status().isNotFound());
    enviar("/api/espacos/" + id + "/membros", "{\"email\":\"%s\"}".formatted(email()), ana)
        .andExpect(status().isNotFound());
    enviar("/api/espacos", "{\"nome\":\" \"}", ana).andExpect(status().isBadRequest());
  }
}
