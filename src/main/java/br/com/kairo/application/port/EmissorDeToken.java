package br.com.kairo.application.port;

import br.com.kairo.domain.identidade.Usuario;

public interface EmissorDeToken {

  String emitir(Usuario usuario);
}
