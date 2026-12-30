package br.com.kairo.config;

import br.com.kairo.application.identidade.AdicionarMembro;
import br.com.kairo.application.identidade.Autenticar;
import br.com.kairo.application.identidade.CadastrarUsuario;
import br.com.kairo.application.identidade.CriarEspaco;
import br.com.kairo.application.identidade.ListarEspacos;
import br.com.kairo.application.port.EmissorDeToken;
import br.com.kairo.application.port.EspacoRepositorio;
import br.com.kairo.application.port.SenhaHasher;
import br.com.kairo.application.port.UsuarioRepositorio;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdentidadeConfig {

  @Bean
  CadastrarUsuario cadastrarUsuario(
      UsuarioRepositorio usuarios, SenhaHasher hasher, EmissorDeToken emissor) {
    return new CadastrarUsuario(usuarios, hasher, emissor);
  }

  @Bean
  Autenticar autenticar(UsuarioRepositorio usuarios, SenhaHasher hasher, EmissorDeToken emissor) {
    return new Autenticar(usuarios, hasher, emissor);
  }

  @Bean
  ListarEspacos listarEspacos(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    return new ListarEspacos(espacos, usuarios);
  }

  @Bean
  CriarEspaco criarEspaco(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    return new CriarEspaco(espacos, usuarios);
  }

  @Bean
  AdicionarMembro adicionarMembro(EspacoRepositorio espacos, UsuarioRepositorio usuarios) {
    return new AdicionarMembro(espacos, usuarios);
  }
}
