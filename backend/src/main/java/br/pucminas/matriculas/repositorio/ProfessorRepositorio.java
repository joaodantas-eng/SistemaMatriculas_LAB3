package br.pucminas.matriculas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Professor;

public interface ProfessorRepositorio extends MongoRepository<Professor, String> {

    Optional<Professor> findByLogin(String login);

    boolean existsByLogin(String login);

    List<Professor> findAllByOrderByNomeAsc();
}
