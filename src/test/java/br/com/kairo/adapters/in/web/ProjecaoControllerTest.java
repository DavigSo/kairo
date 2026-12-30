package br.com.kairo.adapters.in.web;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@ActiveProfiles({"local", "test"})
@AutoConfigureMockMvc
class ProjecaoControllerTest {

  @Autowired private MockMvc mvc;

  @Test
  void devolveOsMesesProjetadosComStatus() throws Exception {
    mvc.perform(get("/api/projecao?meses=3").with(jwt()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.meses.length()").value(3))
        .andExpect(jsonPath("$.meses[0].status").exists())
        .andExpect(jsonPath("$.meses[0].saidasDoMes").isArray());
  }

  @Test
  void rejeitaQuantidadeDeMesesInvalida() throws Exception {
    mvc.perform(get("/api/projecao?meses=0").with(jwt())).andExpect(status().isBadRequest());
  }
}
