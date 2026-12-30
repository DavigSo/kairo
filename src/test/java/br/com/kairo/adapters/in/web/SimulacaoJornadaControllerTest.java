package br.com.kairo.adapters.in.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@ActiveProfiles({"local", "test"})
@AutoConfigureMockMvc
class SimulacaoJornadaControllerTest {

  @Autowired private MockMvc mvc;

  @Test
  void jornadaTrazEtapaEReserva() throws Exception {
    mvc.perform(get("/api/jornada").with(jwt()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.etapa").exists())
        .andExpect(jsonPath("$.reservaMeta").isNumber())
        .andExpect(jsonPath("$.reservaAtual").value(1800.0));
  }

  @Test
  void simulaCompraParceladaComVeredito() throws Exception {
    mvc.perform(
            post("/api/simulacoes/compra")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\":\"TV\",\"valor\":2400,\"parcelas\":6,\"taxaMensal\":2}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.veredito").exists())
        .andExpect(jsonPath("$.impactos.length()").value(6))
        .andExpect(jsonPath("$.jurosTotais").isNumber());
  }

  @Test
  void rejeitaPedidoInvalido() throws Exception {
    mvc.perform(
            post("/api/simulacoes/compra")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"descricao\":\"\",\"valor\":-1,\"parcelas\":0}"))
        .andExpect(status().isBadRequest());
    mvc.perform(
            post("/api/simulacoes/compra")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"descricao\":\"TV\",\"valor\":10,\"parcelas\":1,\"primeiraParcelaEm\":\"2027-13\"}"))
        .andExpect(status().isBadRequest());
  }
}
