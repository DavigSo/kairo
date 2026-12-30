package br.com.kairo.domain.identidade;

import java.util.Locale;
import java.util.regex.Pattern;

public record Email(String valor) {

  private static final Pattern PADRAO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

  public Email {
    if (valor == null) {
      throw new IllegalArgumentException("E-mail obrigatório");
    }
    valor = valor.strip().toLowerCase(Locale.ROOT);
    if (valor.length() > 254 || !PADRAO.matcher(valor).matches()) {
      throw new IllegalArgumentException("E-mail inválido");
    }
  }

  public static Email de(String valor) {
    return new Email(valor);
  }

  @Override
  public String toString() {
    return valor;
  }
}
