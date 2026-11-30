package br.pucminas.matriculas.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

@Document("cobrancas")
@CompoundIndex(name = "aluno_semestre", def = "{'alunoId': 1, 'semestre': 1}", unique = true)
public class Cobranca {

    @Id
    private String id;

    private String alunoId;

    private String semestre;

    private List<ItemCobranca> itens = new ArrayList<>();

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    private LocalDateTime notificadaEm;

    public Cobranca() {
    }

    public Cobranca(String alunoId, String semestre) {
        this.alunoId = alunoId;
        this.semestre = semestre;
    }

    public void atualizarItens(List<ItemCobranca> novosItens, LocalDateTime agora) {
        this.itens = new ArrayList<>(novosItens);
        this.valorTotal = novosItens.stream().map(ItemCobranca::valor).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.notificadaEm = agora;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getSemestre() {
        return semestre;
    }

    public void setSemestre(String semestre) {
        this.semestre = semestre;
    }

    public List<ItemCobranca> getItens() {
        return itens;
    }

    public void setItens(List<ItemCobranca> itens) {
        this.itens = itens;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public LocalDateTime getNotificadaEm() {
        return notificadaEm;
    }

    public void setNotificadaEm(LocalDateTime notificadaEm) {
        this.notificadaEm = notificadaEm;
    }
}
