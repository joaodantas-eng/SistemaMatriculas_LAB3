package br.pucminas.matriculas.cobranca;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import br.pucminas.matriculas.modelo.Cobranca;
import br.pucminas.matriculas.repositorio.CobrancaRepositorio;

@Component
public class SistemaCobrancasInterno implements SistemaCobrancas {

    private final CobrancaRepositorio cobrancas;
    private final Clock relogio;

    public SistemaCobrancasInterno(CobrancaRepositorio cobrancas, Clock relogio) {
        this.cobrancas = cobrancas;
        this.relogio = relogio;
    }

    @Override
    public void notificar(NotificacaoCobranca notificacao) {
        Cobranca cobranca = cobrancas.findByAlunoIdAndSemestre(notificacao.alunoId(), notificacao.semestre())
                .orElseGet(() -> new Cobranca(notificacao.alunoId(), notificacao.semestre()));
        cobranca.atualizarItens(notificacao.itens(), LocalDateTime.now(relogio));
        cobrancas.save(cobranca);
    }
}
