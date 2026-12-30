package br.com.kairo.config;

import br.com.kairo.application.cadastro.DadosDoEspaco;
import br.com.kairo.application.cadastro.GerenciarCadastro;
import br.com.kairo.application.identidade.AcessoAoEspaco;
import br.com.kairo.application.port.CadastroRepositorio;
import br.com.kairo.application.port.EspacoRepositorio;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CadastroConfig {

  @Bean
  AcessoAoEspaco acessoAoEspaco(EspacoRepositorio espacos) {
    return new AcessoAoEspaco(espacos);
  }

  @Bean
  GerenciarCadastro gerenciarCadastro(CadastroRepositorio cadastro, AcessoAoEspaco acesso) {
    return new GerenciarCadastro(cadastro, acesso);
  }

  @Bean
  DadosDoEspaco dadosDoEspaco(CadastroRepositorio cadastro, AcessoAoEspaco acesso) {
    return new DadosDoEspaco(cadastro, acesso);
  }
}
