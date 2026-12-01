package br.pucminas.matriculas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.pucminas.matriculas.modelo.ItemCobranca;

public record CobrancaResposta(String semestre, List<ItemCobranca> itens, BigDecimal valorTotal, LocalDateTime notificadaEm) {
}
