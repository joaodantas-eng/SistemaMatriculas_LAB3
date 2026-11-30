package br.pucminas.matriculas.modelo;

import java.math.BigDecimal;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

public record ItemCobranca(
        String turmaId,
        String disciplina,
        @Field(targetType = FieldType.DECIMAL128) BigDecimal valor) {
}
