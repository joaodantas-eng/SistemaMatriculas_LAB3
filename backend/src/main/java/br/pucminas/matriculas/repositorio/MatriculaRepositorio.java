package br.pucminas.matriculas.repositorio;

import java.util.Collection;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Matricula;
import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.modelo.TipoMatricula;

public interface MatriculaRepositorio extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdOrderByRealizadaEmDesc(String alunoId);

    List<Matricula> findByAlunoIdAndSemestreAndSituacao(String alunoId, String semestre, SituacaoMatricula situacao);

    long countByAlunoIdAndSemestreAndTipoAndSituacao(String alunoId, String semestre, TipoMatricula tipo,
            SituacaoMatricula situacao);

    boolean existsByAlunoIdAndTurmaIdAndSituacao(String alunoId, String turmaId, SituacaoMatricula situacao);

    List<Matricula> findByTurmaIdAndSituacao(String turmaId, SituacaoMatricula situacao);

    List<Matricula> findByTurmaIdInAndSituacao(Collection<String> turmaIds, SituacaoMatricula situacao);

    boolean existsByAlunoId(String alunoId);
}
