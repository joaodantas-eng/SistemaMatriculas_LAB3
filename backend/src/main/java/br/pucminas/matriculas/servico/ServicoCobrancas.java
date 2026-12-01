package br.pucminas.matriculas.servico;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.cobranca.NotificacaoCobranca;
import br.pucminas.matriculas.cobranca.SistemaCobrancas;
import br.pucminas.matriculas.dto.CobrancaResposta;
import br.pucminas.matriculas.modelo.Disciplina;
import br.pucminas.matriculas.modelo.ItemCobranca;
import br.pucminas.matriculas.modelo.Matricula;
import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.modelo.Turma;
import br.pucminas.matriculas.repositorio.CobrancaRepositorio;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;
import br.pucminas.matriculas.repositorio.MatriculaRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;

@Service
public class ServicoCobrancas {

    private final SistemaCobrancas sistemaCobrancas;
    private final CobrancaRepositorio cobrancas;
    private final MatriculaRepositorio matriculas;
    private final TurmaRepositorio turmas;
    private final DisciplinaRepositorio disciplinas;

    public ServicoCobrancas(SistemaCobrancas sistemaCobrancas, CobrancaRepositorio cobrancas,
            MatriculaRepositorio matriculas, TurmaRepositorio turmas, DisciplinaRepositorio disciplinas) {
        this.sistemaCobrancas = sistemaCobrancas;
        this.cobrancas = cobrancas;
        this.matriculas = matriculas;
        this.turmas = turmas;
        this.disciplinas = disciplinas;
    }

    public void notificarMatriculasDoSemestre(String alunoId, String semestre) {
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreAndSituacao(alunoId, semestre,
                SituacaoMatricula.ATIVA);
        Map<String, Turma> turmasPorId = turmas.findAllById(ativas.stream().map(Matricula::getTurmaId).toList())
                .stream().collect(Collectors.toMap(Turma::getId, Function.identity()));
        Map<String, Disciplina> disciplinasPorId = disciplinas
                .findAllById(turmasPorId.values().stream().map(Turma::getDisciplinaId).toList()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        List<ItemCobranca> itens = ativas.stream()
                .map(matricula -> turmasPorId.get(matricula.getTurmaId()))
                .map(turma -> new ItemCobranca(turma.getId(),
                        disciplinasPorId.get(turma.getDisciplinaId()).getNome(), turma.getValor()))
                .toList();
        sistemaCobrancas.notificar(new NotificacaoCobranca(alunoId, semestre, itens));
    }

    public List<CobrancaResposta> listarDoAluno(String alunoId) {
        return cobrancas.findByAlunoIdOrderBySemestreDesc(alunoId).stream()
                .map(cobranca -> new CobrancaResposta(cobranca.getSemestre(), cobranca.getItens(),
                        cobranca.getValorTotal(), cobranca.getNotificadaEm()))
                .toList();
    }
}
