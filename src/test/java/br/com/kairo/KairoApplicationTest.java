package br.com.kairo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"local", "test"})
class KairoApplicationTest {

  @LocalServerPort private int porta;

  @Autowired private TestRestTemplate http;

  @Test
  void sobeEExpoeProbesDeSaude() {
    for (String probe : new String[] {"", "/liveness", "/readiness"}) {
      var resposta =
          http.getForEntity("http://localhost:" + porta + "/actuator/health" + probe, String.class);
      assertThat(resposta.getStatusCode().is2xxSuccessful()).as(probe).isTrue();
    }
  }
}
