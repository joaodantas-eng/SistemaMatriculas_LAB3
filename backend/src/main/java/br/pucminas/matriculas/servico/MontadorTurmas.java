package br.pucminas.matriculas.servico;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.TurmaResposta;
import br.pucminas.matriculas.modelo.Disciplina;
import br.pucminas.matriculas.modelo.Professor;
import br.pucminas.matriculas.modelo.Turma;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;
import br.pucminas.matriculas.repositorio.ProfessorRepositorio;

@Component
public class MontadorTurmas {

    private final DisciplinaRepositorio disciplinas;
    private final ProfessorRepositorio professores;

    public MontadorTurmas(DisciplinaRepositorio disciplinas, ProfessorRepositorio professores) {
        this.disciplinas = disciplinas;
        this.professores = professores;
    }

    public List<TurmaResposta> montar(Collection<Turma> turmas) {
        Map<String, Disciplina> disciplinasPorId = disciplinas
                .findAllById(turmas.stream().map(Turma::getDisciplinaId).distinct().toList()).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        Map<String, Professor> professoresPorId = professores
                .findAllById(turmas.stream().map(Turma::getProfessorId).distinct().toList()).stream()
                .collect(Collectors.toMap(Professor::getId, Function.identity()));
        return turmas.stream()
                .map(turma -> montar(turma, disciplinasPorId.get(turma.getDisciplinaId()),
                        professoresPorId.get(turma.getProfessorId())))
                .sorted((uma, outra) -> uma.disciplina().compareToIgnoreCase(outra.disciplina()))
                .toList();
    }

    public TurmaResposta montar(Turma turma) {
        return montar(List.of(turma)).getFirst();
    }

    private static TurmaResposta montar(Turma turma, Disciplina disciplina, Professor professor) {
        return new TurmaResposta(
                turma.getId(),
                turma.getSemestre(),
                turma.getDisciplinaId(),
                disciplina == null ? "" : disciplina.getCodigo(),
                disciplina == null ? "Disciplina removida" : disciplina.getNome(),
                disciplina == null ? 0 : disciplina.getCreditos(),
                turma.getProfessorId(),
                professor == null ? "Professor removido" : professor.getNome(),
                turma.getValor(),
                turma.getInscritos(),
                turma.vagasRestantes(),
                turma.getSituacao());
    }
}
