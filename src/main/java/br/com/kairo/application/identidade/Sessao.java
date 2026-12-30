package br.com.kairo.application.identidade;

import br.com.kairo.domain.identidade.Usuario;

public record Sessao(Usuario usuario, String token) {}
