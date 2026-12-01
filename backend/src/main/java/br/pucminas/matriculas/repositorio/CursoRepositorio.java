package br.pucminas.matriculas.repositorio;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Curso;

public interface CursoRepositorio extends MongoRepository<Curso, String> {

    boolean existsByNomeIgnoreCase(String nome);

    List<Curso> findAllByOrderByNomeAsc();
}
