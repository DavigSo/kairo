package br.com.kairo.config;

import br.com.kairo.application.ConsultarJornada;
import br.com.kairo.application.ConsultarProjecao;
import br.com.kairo.application.SimularCompra;
import br.com.kairo.application.port.FontesDeMovimentosPort;
import br.com.kairo.application.port.ReservaPort;
import br.com.kairo.domain.consultor.ConsultorCompra;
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
  ConsultarProjecao consultarProjecao(
      FontesDeMovimentosPort fontes, MotorProjecao motor, Clock relogio) {
    return new ConsultarProjecao(fontes, motor, relogio);
  }

  @Bean
  ConsultarJornada consultarJornada(
      FontesDeMovimentosPort fontes,
      ReservaPort reserva,
      MotorProjecao motor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    return new ConsultarJornada(fontes, reserva, motor, calculadora, relogio);
  }

  @Bean
  SimularCompra simularCompra(
      FontesDeMovimentosPort fontes,
      ReservaPort reserva,
      MotorProjecao motor,
      CalculadoraJornada calculadora,
      Clock relogio) {
    return new SimularCompra(fontes, reserva, new ConsultorCompra(motor), calculadora, relogio);
  }
}
