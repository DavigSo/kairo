package br.com.kairo.adapters.out.security;

import br.com.kairo.application.port.EmissorDeToken;
import br.com.kairo.config.JwtProperties;
import br.com.kairo.domain.identidade.Usuario;
import java.time.Clock;
import java.time.Instant;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
class JwtEmissorDeToken implements EmissorDeToken {

  static final String EMISSOR = "kairo-api";

  private final JwtEncoder encoder;
  private final JwtProperties propriedades;
  private final Clock relogio;

  JwtEmissorDeToken(JwtEncoder encoder, JwtProperties propriedades, Clock relogio) {
    this.encoder = encoder;
    this.propriedades = propriedades;
    this.relogio = relogio;
  }

  @Override
  public String emitir(Usuario usuario) {
    Instant agora = relogio.instant();
    var claims =
        JwtClaimsSet.builder()
            .issuer(EMISSOR)
            .subject(usuario.id())
            .issuedAt(agora)
            .expiresAt(agora.plus(propriedades.validade()))
            .build();
    var cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
    return encoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
  }
}
