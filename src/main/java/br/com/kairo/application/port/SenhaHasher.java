package br.com.kairo.application.port;

public interface SenhaHasher {

  String hash(String senha);

  boolean confere(String senha, String hash);
}
