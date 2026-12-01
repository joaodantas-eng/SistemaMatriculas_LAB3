package br.pucminas.matriculas.repositorio;

import java.util.Optional;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.modelo.SituacaoTurma;
import br.pucminas.matriculas.modelo.Turma;

@Component
public class VagasTurma {

    private final MongoTemplate mongo;

    public VagasTurma(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public Optional<Turma> ocuparVaga(String turmaId) {
        Query turmaComVaga = Query.query(Criteria.where("_id").is(turmaId)
                .and("situacao").is(SituacaoTurma.ABERTA)
                .and("inscritos").lt(Turma.MAXIMO_ALUNOS));
        Turma turma = mongo.findAndModify(turmaComVaga, new Update().inc("inscritos", 1),
                FindAndModifyOptions.options().returnNew(true), Turma.class);
        if (turma == null) {
            return Optional.empty();
        }
        if (turma.getInscritos() >= Turma.MAXIMO_ALUNOS) {
            Query lotada = Query.query(Criteria.where("_id").is(turmaId)
                    .and("situacao").is(SituacaoTurma.ABERTA)
                    .and("inscritos").gte(Turma.MAXIMO_ALUNOS));
            mongo.updateFirst(lotada, Update.update("situacao", SituacaoTurma.LOTADA), Turma.class);
            turma.setSituacao(SituacaoTurma.LOTADA);
        }
        return Optional.of(turma);
    }

    public void definirSituacao(String turmaId, SituacaoTurma situacao) {
        mongo.updateFirst(Query.query(Criteria.where("_id").is(turmaId)), Update.update("situacao", situacao), Turma.class);
    }

    public void liberarVaga(String turmaId) {
        Query turmaComInscritos = Query.query(Criteria.where("_id").is(turmaId)
                .and("situacao").in(SituacaoTurma.ABERTA, SituacaoTurma.LOTADA)
                .and("inscritos").gt(0));
        mongo.updateFirst(turmaComInscritos, new Update().inc("inscritos", -1), Turma.class);
        Query reabrir = Query.query(Criteria.where("_id").is(turmaId)
                .and("situacao").is(SituacaoTurma.LOTADA)
                .and("inscritos").lt(Turma.MAXIMO_ALUNOS));
        mongo.updateFirst(reabrir, Update.update("situacao", SituacaoTurma.ABERTA), Turma.class);
    }
}
