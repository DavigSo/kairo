package br.com.kairo.domain.consultor;

import br.com.kairo.domain.projecao.StatusMes;
import br.com.kairo.domain.shared.Competencia;
import br.com.kairo.domain.shared.Money;
import br.com.kairo.domain.shared.Percentual;
import java.util.Optional;

public record ImpactoNoMes(
    Competencia competencia,
    StatusMes statusSem,
    StatusMes statusCom,
    Money saldoSem,
    Money saldoCom,
    Optional<Percentual> comprometimentoParcelasCom) {}
