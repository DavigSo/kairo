package br.com.kairo.config;

import br.com.kairo.application.ConsultarJornada;
import br.com.kairo.application.ConsultarProjecao;
import br.com.kairo.application.SimularCompra;
import br.com.kairo.application.SimularRenegociacao;
import br.com.kairo.application.cadastro.DadosDoEspaco;
import br.com.kairo.domain.consultor.ConsultorCompra;
import br.com.kairo.domain.consultor.ConsultorRenegociacao;
import br.com.kairo.domain.jornada.CalculadoraJornada;
import br.com.kairo.domain.projecao.ClassificadorSaude;
import br.com.kairo.domain.projecao.MotorProjecao;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProjecaoConfig {

  @Bean
  Clock relogio() {
    return Clock.systemDefaultZone();
  }

  @Bean
  MotorProjecao motorProjecao() {
    return new MotorProjecao(ClassificadorSaude.padrao());
  }

  @Bean
  CalculadoraJornada calculadoraJornada() {
    return new CalculadoraJornada();
  }

  @Bean
  ConsultarProjecao consultarProjecao(DadosDoEspaco dados, MotorProjecao motor, Clock relogio) {
    return new ConsultarProjecao(dados, motor, relogio);
  }

  @Bean
  ConsultarJornada consultarJornada(
      DadosDoEspaco dados, MotorProjecao motor, CalculadoraJornada calculadora, Clock relogio) {
    return new ConsultarJornada(dados, motor, calculadora, relogio);
  }

  @Bean
  SimularCompra simularCompra(
      DadosDoEspaco dados, MotorProjecao motor, CalculadoraJornada calculadora, Clock relogio) {
    return new SimularCompra(dados, new ConsultorCompra(motor), calculadora, relogio);
  }

  @Bean
  SimularRenegociacao simularRenegociacao(
      DadosDoEspaco dados, MotorProjecao motor, CalculadoraJornada calculadora, Clock relogio) {
    return new SimularRenegociacao(dados, new ConsultorRenegociacao(motor), calculadora, relogio);
  }
}
