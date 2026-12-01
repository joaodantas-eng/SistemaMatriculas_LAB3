package br.pucminas.matriculas.repositorio;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Secretaria;

public interface SecretariaRepositorio extends MongoRepository<Secretaria, String> {

    Optional<Secretaria> findByLogin(String login);

    boolean existsByLogin(String login);
}
