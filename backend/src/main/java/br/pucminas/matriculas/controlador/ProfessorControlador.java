package br.pucminas.matriculas.controlador;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.AlunoDaTurmaResposta;
import br.pucminas.matriculas.dto.TurmaResposta;
import br.pucminas.matriculas.servico.ServicoTurmasProfessor;

@RestController
@RequestMapping("/api/professor")
public class ProfessorControlador {

    private final ServicoTurmasProfessor servicoTurmasProfessor;

    public ProfessorControlador(ServicoTurmasProfessor servicoTurmasProfessor) {
        this.servicoTurmasProfessor = servicoTurmasProfessor;
    }

    @GetMapping("/turmas")
    public List<TurmaResposta> turmas(@AuthenticationPrincipal Jwt token) {
        return servicoTurmasProfessor.turmasDoProfessor(token.getSubject());
    }

    @GetMapping("/turmas/{id}/alunos")
    public List<AlunoDaTurmaResposta> alunosDaTurma(@AuthenticationPrincipal Jwt token, @PathVariable String id) {
        return servicoTurmasProfessor.alunosDaTurma(token.getSubject(), id);
    }
}
