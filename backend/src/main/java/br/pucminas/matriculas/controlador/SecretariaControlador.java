package br.pucminas.matriculas.controlador;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.AlunoRequisicao;
import br.pucminas.matriculas.dto.AlunoResposta;
import br.pucminas.matriculas.dto.CurriculoRequisicao;
import br.pucminas.matriculas.dto.CurriculoResposta;
import br.pucminas.matriculas.dto.CursoRequisicao;
import br.pucminas.matriculas.dto.CursoResposta;
import br.pucminas.matriculas.dto.DisciplinaRequisicao;
import br.pucminas.matriculas.dto.DisciplinaResposta;
import br.pucminas.matriculas.dto.EncerramentoResposta;
import br.pucminas.matriculas.dto.ProfessorRequisicao;
import br.pucminas.matriculas.dto.ProfessorResposta;
import br.pucminas.matriculas.servico.ServicoAluno;
import br.pucminas.matriculas.servico.ServicoCurriculo;
import br.pucminas.matriculas.servico.ServicoCurso;
import br.pucminas.matriculas.servico.ServicoDisciplina;
import br.pucminas.matriculas.servico.ServicoProfessor;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/secretaria")
public class SecretariaControlador {

    private final ServicoCurso servicoCurso;
    private final ServicoDisciplina servicoDisciplina;
    private final ServicoProfessor servicoProfessor;
    private final ServicoAluno servicoAluno;
    private final ServicoCurriculo servicoCurriculo;

    public SecretariaControlador(ServicoCurso servicoCurso, ServicoDisciplina servicoDisciplina,
            ServicoProfessor servicoProfessor, ServicoAluno servicoAluno, ServicoCurriculo servicoCurriculo) {
        this.servicoCurso = servicoCurso;
        this.servicoDisciplina = servicoDisciplina;
        this.servicoProfessor = servicoProfessor;
        this.servicoAluno = servicoAluno;
        this.servicoCurriculo = servicoCurriculo;
    }

    @GetMapping("/cursos")
    public List<CursoResposta> listarCursos() {
        return servicoCurso.listar();
    }

    @PostMapping("/cursos")
    @ResponseStatus(HttpStatus.CREATED)
    public CursoResposta criarCurso(@Valid @RequestBody CursoRequisicao requisicao) {
        return servicoCurso.criar(requisicao);
    }

    @PutMapping("/cursos/{id}")
    public CursoResposta atualizarCurso(@PathVariable String id, @Valid @RequestBody CursoRequisicao requisicao) {
        return servicoCurso.atualizar(id, requisicao);
    }

    @DeleteMapping("/cursos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirCurso(@PathVariable String id) {
        servicoCurso.excluir(id);
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResposta> listarDisciplinas(@RequestParam(required = false) String cursoId) {
        return servicoDisciplina.listar(cursoId);
    }

    @PostMapping("/disciplinas")
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResposta criarDisciplina(@Valid @RequestBody DisciplinaRequisicao requisicao) {
        return servicoDisciplina.criar(requisicao);
    }

    @PutMapping("/disciplinas/{id}")
    public DisciplinaResposta atualizarDisciplina(@PathVariable String id,
            @Valid @RequestBody DisciplinaRequisicao requisicao) {
        return servicoDisciplina.atualizar(id, requisicao);
    }

    @DeleteMapping("/disciplinas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirDisciplina(@PathVariable String id) {
        servicoDisciplina.excluir(id);
    }

    @GetMapping("/professores")
    public List<ProfessorResposta> listarProfessores() {
        return servicoProfessor.listar();
    }

    @PostMapping("/professores")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResposta criarProfessor(@Valid @RequestBody ProfessorRequisicao requisicao) {
        return servicoProfessor.criar(requisicao);
    }

    @PutMapping("/professores/{id}")
    public ProfessorResposta atualizarProfessor(@PathVariable String id,
            @Valid @RequestBody ProfessorRequisicao requisicao) {
        return servicoProfessor.atualizar(id, requisicao);
    }

    @DeleteMapping("/professores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirProfessor(@PathVariable String id) {
        servicoProfessor.excluir(id);
    }

    @GetMapping("/alunos")
    public List<AlunoResposta> listarAlunos() {
        return servicoAluno.listar();
    }

    @PostMapping("/alunos")
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResposta criarAluno(@Valid @RequestBody AlunoRequisicao requisicao) {
        return servicoAluno.criar(requisicao);
    }

    @PutMapping("/alunos/{id}")
    public AlunoResposta atualizarAluno(@PathVariable String id, @Valid @RequestBody AlunoRequisicao requisicao) {
        return servicoAluno.atualizar(id, requisicao);
    }

    @DeleteMapping("/alunos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirAluno(@PathVariable String id) {
        servicoAluno.excluir(id);
    }

    @GetMapping("/curriculos")
    public List<CurriculoResposta> listarCurriculos() {
        return servicoCurriculo.listar();
    }

    @GetMapping("/curriculos/{id}")
    public CurriculoResposta detalharCurriculo(@PathVariable String id) {
        return servicoCurriculo.detalhar(id);
    }

    @PostMapping("/curriculos")
    @ResponseStatus(HttpStatus.CREATED)
    public CurriculoResposta gerarCurriculo(@Valid @RequestBody CurriculoRequisicao requisicao) {
        return servicoCurriculo.gerar(requisicao);
    }

    @PostMapping("/curriculos/{id}/encerramento")
    public EncerramentoResposta encerrarPeriodo(@PathVariable String id) {
        return servicoCurriculo.encerrarPeriodo(id);
    }
}
