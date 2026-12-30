package br.com.kairo.domain.projecao;

/**
 * Uma regra de saúde; devolve VERDE quando não se aplica. Novas regras entram sem mexer nas demais.
 */
@FunctionalInterface
public interface RegraDeSaude {

  StatusMes avaliar(IndicadoresMes indicadores, ConfiguracaoSaude configuracao);
}
