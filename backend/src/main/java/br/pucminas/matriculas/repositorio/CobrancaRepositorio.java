package br.pucminas.matriculas.repositorio;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.matriculas.modelo.Cobranca;

public interface CobrancaRepositorio extends MongoRepository<Cobranca, String> {

    Optional<Cobranca> findByAlunoIdAndSemestre(String alunoId, String semestre);

    List<Cobranca> findByAlunoIdOrderBySemestreDesc(String alunoId);
}
