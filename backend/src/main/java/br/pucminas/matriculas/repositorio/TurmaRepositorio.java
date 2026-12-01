package br.pucminas.matriculas.repositorio;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Turma;

public interface TurmaRepositorio extends MongoRepository<Turma, String> {

    List<Turma> findByCurriculoId(String curriculoId);

    List<Turma> findByProfessorIdOrderBySemestreDesc(String professorId);

    boolean existsByDisciplinaId(String disciplinaId);

    boolean existsByProfessorId(String professorId);
}
