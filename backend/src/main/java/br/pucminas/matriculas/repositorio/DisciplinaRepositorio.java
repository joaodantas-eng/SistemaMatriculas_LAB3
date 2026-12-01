package br.pucminas.matriculas.repositorio;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Disciplina;

public interface DisciplinaRepositorio extends MongoRepository<Disciplina, String> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCursoId(String cursoId);

    long countByCursoId(String cursoId);

    List<Disciplina> findByCursoIdOrderByNomeAsc(String cursoId);

    List<Disciplina> findAllByOrderByNomeAsc();
}
