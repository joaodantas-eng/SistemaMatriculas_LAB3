package br.pucminas.matriculas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Curriculo;
import br.pucminas.matriculas.modelo.SituacaoCurriculo;

public interface CurriculoRepositorio extends MongoRepository<Curriculo, String> {

    boolean existsBySemestreAndCursoId(String semestre, String cursoId);

    boolean existsByCursoId(String cursoId);

    List<Curriculo> findAllByOrderBySemestreDesc();

    Optional<Curriculo> findFirstByCursoIdAndSituacaoOrderBySemestreDesc(String cursoId, SituacaoCurriculo situacao);
}
