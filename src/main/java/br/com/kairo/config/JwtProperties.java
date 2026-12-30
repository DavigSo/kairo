package br.com.kairo.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code segredo}: chave HMAC com no mínimo 32 bytes; vem do ambiente, nunca do código. */
@ConfigurationProperties(prefix = "kairo.jwt")
public record JwtProperties(String segredo, Duration validade) {

  public JwtProperties {
    if (segredo == null || segredo.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("kairo.jwt.segredo deve ter ao menos 32 bytes");
    }
    validade = validade == null ? Duration.ofHours(8) : validade;
  }
}
