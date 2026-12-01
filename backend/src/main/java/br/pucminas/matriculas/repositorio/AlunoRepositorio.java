package br.pucminas.matriculas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Aluno;

public interface AlunoRepositorio extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByMatricula(String matricula);

    boolean existsByCursoId(String cursoId);

    List<Aluno> findAllByOrderByNomeAsc();
}
