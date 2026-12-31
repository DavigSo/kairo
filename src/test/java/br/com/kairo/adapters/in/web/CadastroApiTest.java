package br.com.kairo.adapters.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"local", "test"})
class CadastroApiTest {

  @Autowired private MockMvc mvc;
  @Autowired private ObjectMapper json;

  private String token;
  private String espaco;

  @BeforeEach
  void cadastrarUsuario() throws Exception {
    var cadastro =
        "{\"nome\":\"Ana\",\"email\":\"%s@teste.com\",\"senha\":\"senha-segura-1\"}"
            .formatted(UUID.randomUUID());
    var sessao =
        json.readTree(
            mvc.perform(
                    post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro))
                .andReturn()
                .getResponse()
                .getContentAsString());
    token = sessao.get("token").asText();
    var espacos =
        json.readTree(
            mvc.perform(autenticado(get("/api/espacos")))
                .andReturn()
                .getResponse()
                .getContentAsString());
    espaco = espacos.get(0).get("id").asText();
  }

  private MockHttpServletRequestBuilder autenticado(MockHttpServletRequestBuilder req) {
    return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
  }

  private JsonNode enviar(MockHttpServletRequestBuilder req, String corpo, int esperado)
      throws Exception {
    var resposta =
        mvc.perform(autenticado(req).content(corpo))
            .andExpect(status().is(esperado))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return resposta.isEmpty() ? null : json.readTree(resposta);
  }

  private String base() {
    return "/api/espacos/" + espaco + "/cadastro";
  }

  private String salario() {
    var desde = YearMonth.now().toString();
    return """
        {"titular":"Ana","nome":"Salário","tipoReceita":"SALARIO","desde":"%s",
         "pagamentos":[{"dia":5,"valor":3000.00},{"dia":20,"valor":2000.00}]}"""
        .formatted(desde);
  }

  @Test
  void cadastraListaAtualizaERemoveItens() throws Exception {
    var criado = enviar(post(base() + "/receitas"), salario(), 201);
    var id = criado.get("id").asText();

    mvc.perform(autenticado(get(base())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.receitas.length()").value(1))
        .andExpect(jsonPath("$.receitas[0].nome").value("Salário"))
        .andExpect(jsonPath("$.despesas.length()").value(0))
        .andExpect(jsonPath("$.reserva").value(0));

    enviar(put(base() + "/receitas/" + id), salario().replace("Salário", "Salário Ana"), 200);
    mvc.perform(autenticado(get(base())))
        .andExpect(jsonPath("$.receitas[0].nome").value("Salário Ana"));

    enviar(delete(base() + "/receitas/" + id), "", 204);
    enviar(delete(base() + "/receitas/" + id), "", 404);
  }

  @Test
  void validaOsDadosDoItem() throws Exception {
    enviar(post(base() + "/receitas"), salario().replace("3000.00", "-1"), 400);
    enviar(post(base() + "/despesas"), "{\"nome\":\"\",\"dia\":10,\"valor\":5}", 400);
    enviar(
        post(base() + "/despesas"),
        "{\"nome\":\"Luz\",\"dia\":40,\"valor\":5,\"desde\":\"2027-01\"}",
        400);
    enviar(post(base() + "/coisas"), "{}", 400);
    enviar(post(base() + "/despesas"), "{\"nome\":\"Luz\",\"dia\":10,\"valor\":5}", 400);
    enviar(post(base() + "/despesas"), "{\"nome\":\"Luz\",\"dia\":10,\"desde\":\"2027-01\"}", 400);
    enviar(post(base() + "/acordos"), "{\"nome\":\"Rafha\",\"dia\":10}", 400);
  }

  @Test
  void projetaAPartirDoCadastroEConsideraDividaSemPlanoSoNoSaldo() throws Exception {
    var hoje = YearMonth.now();
    enviar(post(base() + "/receitas"), salario(), 201);
    enviar(
        post(base() + "/despesas"),
        "{\"nome\":\"Aluguel\",\"dia\":15,\"valor\":1500,\"variavel\":false,\"desde\":\"%s\"}"
            .formatted(hoje),
        201);
    enviar(
        post(base() + "/acordos"),
        ("{\"nome\":\"Rafha\",\"valorParcela\":299,\"totalParcelas\":5,\"parcelasPagas\":0,"
                + "\"proximaParcelaEm\":\"%s\",\"dia\":10}")
            .formatted(hoje),
        201);
    enviar(post(base() + "/dividas"), "{\"nome\":\"Sicredi\",\"saldo\":13283.27}", 201);
    enviar(
        post(base() + "/cartoes"),
        ("{\"nome\":\"Nubank\",\"fechamento\":6,\"vencimento\":13,\"compras\":"
                + "[{\"descricao\":\"TV\",\"total\":1200,\"parcelas\":4,\"data\":\"%s\"}]}")
            .formatted(LocalDate.now()),
        201);
    enviar(put(base() + "/reserva"), "{\"valor\":250.50}", 204);

    mvc.perform(autenticado(get("/api/espacos/" + espaco + "/projecao?meses=3")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.meses.length()").value(3))
        .andExpect(jsonPath("$.meses[0].receitas").value(5000.0))
        .andExpect(jsonPath("$.meses[0].saidasDoMes[0].pago").isBoolean());
    mvc.perform(autenticado(get("/api/espacos/" + espaco + "/jornada")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.reservaAtual").value(250.5));
    enviar(
        post("/api/espacos/" + espaco + "/simulacoes/compra"),
        "{\"descricao\":\"TV\",\"valor\":2400,\"parcelas\":6,\"taxaMensal\":2}",
        200);
  }

  @Test
  void marcosDeReservaSaoSalvosOrdenadosEAparecemNaJornada() throws Exception {
    mvc.perform(autenticado(get(base() + "/reserva/marcos")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.marcos.length()").value(0));
    enviar(
        put(base() + "/reserva/marcos"),
        "{\"marcos\":[{\"ate\":\"2099-12\",\"salarios\":3},{\"ate\":\"2099-06\",\"salarios\":1}]}",
        204);

    mvc.perform(autenticado(get(base() + "/reserva/marcos")))
        .andExpect(jsonPath("$.marcos[0].ate").value("2099-06"))
        .andExpect(jsonPath("$.marcos[1].salarios").value(3));
    mvc.perform(autenticado(get("/api/espacos/" + espaco + "/jornada")))
        .andExpect(jsonPath("$.metas.length()").value(2));
    enviar(
        put(base() + "/reserva/marcos"),
        "{\"marcos\":[{\"ate\":\"2099-06\",\"salarios\":1},{\"ate\":\"2099-06\",\"salarios\":2}]}",
        400);
    enviar(
        put(base() + "/reserva/marcos"),
        "{\"marcos\":[{\"ate\":\"2099-06\",\"salarios\":0}]}",
        400);
  }

  @Test
  void simulaRenegociacaoDeUmaDividaDoEspaco() throws Exception {
    enviar(post(base() + "/receitas"), salario(), 201);
    var divida =
        enviar(post(base() + "/dividas"), "{\"nome\":\"Sicredi\",\"saldo\":1000}", 201)
            .get("id")
            .asText();
    var url = "/api/espacos/" + espaco + "/simulacoes/renegociacao";

    var corpo =
        "{\"dividaId\":\"%s\",\"desconto\":20,\"entrada\":200,\"parcelas\":3,\"taxaMensal\":0}";
    mvc.perform(autenticado(post(url)).content(corpo.formatted(divida)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.economia").value(200.0))
        .andExpect(jsonPath("$.valorParcela").value(200.0))
        .andExpect(jsonPath("$.impactos.length()").value(4));
    enviar(post(url), corpo.formatted("inexistente"), 404);
    enviar(post(url), corpo.formatted(divida).replace("\"entrada\":200", "\"entrada\":900"), 400);
  }

  @Test
  void quemNaoParticipaDoEspacoNaoEnxergaNada() throws Exception {
    var outro =
        json.readTree(
            mvc.perform(
                    post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                            "{\"nome\":\"Bia\",\"email\":\"%s@teste.com\",\"senha\":\"senha-segura-1\"}"
                                .formatted(UUID.randomUUID())))
                .andReturn()
                .getResponse()
                .getContentAsString());
    var tokenDeOutro = outro.get("token").asText();
    for (var req :
        new MockHttpServletRequestBuilder[] {
          get(base()),
          get("/api/espacos/" + espaco + "/projecao"),
          get("/api/espacos/" + espaco + "/jornada")
        }) {
      mvc.perform(req.header("Authorization", "Bearer " + tokenDeOutro))
          .andExpect(status().isNotFound());
    }
  }

  @Test
  void rejeitaRequisicoesSemToken() throws Exception {
    mvc.perform(get(base())).andExpect(status().isUnauthorized());
  }
}
