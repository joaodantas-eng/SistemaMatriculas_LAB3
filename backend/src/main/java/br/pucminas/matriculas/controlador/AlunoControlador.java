package br.pucminas.matriculas.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.CobrancaResposta;
import br.pucminas.matriculas.dto.MatriculaRequisicao;
import br.pucminas.matriculas.dto.MatriculaResposta;
import br.pucminas.matriculas.dto.PainelMatriculaResposta;
import br.pucminas.matriculas.servico.ServicoCobrancas;
import br.pucminas.matriculas.servico.ServicoMatricula;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aluno")
public class AlunoControlador {

    private final ServicoMatricula servicoMatricula;
    private final ServicoCobrancas servicoCobrancas;

    public AlunoControlador(ServicoMatricula servicoMatricula, ServicoCobrancas servicoCobrancas) {
        this.servicoMatricula = servicoMatricula;
        this.servicoCobrancas = servicoCobrancas;
    }

    @GetMapping("/painel")
    public PainelMatriculaResposta painel(@AuthenticationPrincipal Jwt token) {
        return servicoMatricula.painel(token.getSubject());
    }

    @GetMapping("/matriculas")
    public List<MatriculaResposta> historico(@AuthenticationPrincipal Jwt token) {
        return servicoMatricula.historico(token.getSubject());
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResposta matricular(@AuthenticationPrincipal Jwt token,
            @Valid @RequestBody MatriculaRequisicao requisicao) {
        return servicoMatricula.matricular(token.getSubject(), requisicao.turmaId(), requisicao.tipo());
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@AuthenticationPrincipal Jwt token, @PathVariable String id) {
        servicoMatricula.cancelar(token.getSubject(), id);
    }

    @GetMapping("/cobrancas")
    public List<CobrancaResposta> cobrancas(@AuthenticationPrincipal Jwt token) {
        return servicoCobrancas.listarDoAluno(token.getSubject());
    }
}
