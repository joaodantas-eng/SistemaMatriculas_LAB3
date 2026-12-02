package br.pucminas.matriculas.servico;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoDaTurmaResposta;
import br.pucminas.matriculas.dto.TurmaResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.modelo.Aluno;
import br.pucminas.matriculas.modelo.Matricula;
import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.MatriculaRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;

@Service
public class ServicoTurmasProfessor {

    private final TurmaRepositorio turmas;
    private final MatriculaRepositorio matriculas;
    private final AlunoRepositorio alunos;
    private final MontadorTurmas montadorTurmas;

    public ServicoTurmasProfessor(TurmaRepositorio turmas, MatriculaRepositorio matriculas, AlunoRepositorio alunos,
            MontadorTurmas montadorTurmas) {
        this.turmas = turmas;
        this.matriculas = matriculas;
        this.alunos = alunos;
        this.montadorTurmas = montadorTurmas;
    }

    public List<TurmaResposta> turmasDoProfessor(String professorId) {
        return montadorTurmas.montar(turmas.findByProfessorIdOrderBySemestreDesc(professorId)).stream()
                .sorted(Comparator.comparing(TurmaResposta::semestre).reversed()
                        .thenComparing(TurmaResposta::disciplina, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<AlunoDaTurmaResposta> alunosDaTurma(String professorId, String turmaId) {
        turmas.findById(turmaId)
                .filter(turma -> turma.getProfessorId().equals(professorId))
                .orElseThrow(() -> new NaoEncontradoExcecao("Turma não encontrada entre as suas"));
        List<Matricula> ativas = matriculas.findByTurmaIdAndSituacao(turmaId, SituacaoMatricula.ATIVA);
        Map<String, Aluno> alunosPorId = alunos.findAllById(ativas.stream().map(Matricula::getAlunoId).toList())
                .stream().collect(Collectors.toMap(Aluno::getId, Function.identity()));
        return ativas.stream()
                .filter(matricula -> alunosPorId.containsKey(matricula.getAlunoId()))
                .map(matricula -> {
                    Aluno aluno = alunosPorId.get(matricula.getAlunoId());
                    return new AlunoDaTurmaResposta(aluno.getId(), aluno.getNome(), aluno.getMatricula(),
                            aluno.getEmail(), matricula.getTipo());
                })
                .sorted(Comparator.comparing(AlunoDaTurmaResposta::nome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
