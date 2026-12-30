package br.com.kairo.config;

import br.com.kairo.application.ConsultarProjecao;
import br.com.kairo.application.port.FontesDeMovimentosPort;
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
  ConsultarProjecao consultarProjecao(
      FontesDeMovimentosPort fontes, MotorProjecao motor, Clock relogio) {
    return new ConsultarProjecao(fontes, motor, relogio);
  }
}
