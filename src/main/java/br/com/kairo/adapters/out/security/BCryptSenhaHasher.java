package br.com.kairo.adapters.out.security;

import br.com.kairo.application.port.SenhaHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class BCryptSenhaHasher implements SenhaHasher {

  private final PasswordEncoder encoder;

  BCryptSenhaHasher(PasswordEncoder encoder) {
    this.encoder = encoder;
  }

  @Override
  public String hash(String senha) {
    return encoder.encode(senha);
  }

  @Override
  public boolean confere(String senha, String hash) {
    return encoder.matches(senha, hash);
  }
}
