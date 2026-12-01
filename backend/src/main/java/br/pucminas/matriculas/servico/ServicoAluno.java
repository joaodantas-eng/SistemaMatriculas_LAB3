package br.pucminas.matriculas.servico;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.AlunoRequisicao;
import br.pucminas.matriculas.dto.AlunoResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Aluno;
import br.pucminas.matriculas.modelo.Curso;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.CursoRepositorio;
import br.pucminas.matriculas.repositorio.MatriculaRepositorio;

@Service
public class ServicoAluno {

    private final AlunoRepositorio alunos;
    private final CursoRepositorio cursos;
    private final MatriculaRepositorio matriculas;
    private final ServicoAutenticacao servicoAutenticacao;
    private final PasswordEncoder codificadorSenha;

    public ServicoAluno(AlunoRepositorio alunos, CursoRepositorio cursos, MatriculaRepositorio matriculas,
            ServicoAutenticacao servicoAutenticacao, PasswordEncoder codificadorSenha) {
        this.alunos = alunos;
        this.cursos = cursos;
        this.matriculas = matriculas;
        this.servicoAutenticacao = servicoAutenticacao;
        this.codificadorSenha = codificadorSenha;
    }

    public List<AlunoResposta> listar() {
        Map<String, String> nomesDosCursos = cursos.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        return alunos.findAllByOrderByNomeAsc().stream()
                .map(aluno -> paraResposta(aluno, nomesDosCursos.get(aluno.getCursoId())))
                .toList();
    }

    public Aluno buscar(String id) {
        return alunos.findById(id).orElseThrow(() -> new NaoEncontradoExcecao("Aluno não encontrado"));
    }

    public AlunoResposta criar(AlunoRequisicao requisicao) {
        if (requisicao.senha() == null || requisicao.senha().isBlank()) {
            throw new RegraNegocioExcecao("Informe a senha do aluno");
        }
        Curso curso = buscarCurso(requisicao.cursoId());
        String login = ServicoAutenticacao.normalizarLogin(requisicao.login());
        servicoAutenticacao.garantirLoginDisponivel(login, null);
        String numeroMatricula = requisicao.matricula().trim();
        if (alunos.existsByMatricula(numeroMatricula)) {
            throw new RegraNegocioExcecao("Já existe um aluno com a matrícula " + numeroMatricula);
        }
        Aluno aluno = new Aluno(requisicao.nome().trim(), login, numeroMatricula, requisicao.email(), curso.getId());
        aluno.definirSenha(requisicao.senha(), codificadorSenha);
        return paraResposta(alunos.save(aluno), curso.getNome());
    }

    public AlunoResposta atualizar(String id, AlunoRequisicao requisicao) {
        Aluno aluno = buscar(id);
        Curso curso = buscarCurso(requisicao.cursoId());
        String login = ServicoAutenticacao.normalizarLogin(requisicao.login());
        servicoAutenticacao.garantirLoginDisponivel(login, id);
        String numeroMatricula = requisicao.matricula().trim();
        if (!aluno.getMatricula().equals(numeroMatricula) && alunos.existsByMatricula(numeroMatricula)) {
            throw new RegraNegocioExcecao("Já existe um aluno com a matrícula " + numeroMatricula);
        }
        aluno.setNome(requisicao.nome().trim());
        aluno.setLogin(login);
        aluno.setMatricula(numeroMatricula);
        aluno.setEmail(requisicao.email());
        aluno.setCursoId(curso.getId());
        if (requisicao.senha() != null && !requisicao.senha().isBlank()) {
            aluno.definirSenha(requisicao.senha(), codificadorSenha);
        }
        return paraResposta(alunos.save(aluno), curso.getNome());
    }

    public void excluir(String id) {
        Aluno aluno = buscar(id);
        if (matriculas.existsByAlunoId(id)) {
            throw new RegraNegocioExcecao("O aluno já tem matrículas registradas e não pode ser excluído");
        }
        alunos.delete(aluno);
    }

    private Curso buscarCurso(String cursoId) {
        return cursos.findById(cursoId).orElseThrow(() -> new NaoEncontradoExcecao("Curso não encontrado"));
    }

    private static AlunoResposta paraResposta(Aluno aluno, String nomeDoCurso) {
        return new AlunoResposta(aluno.getId(), aluno.getNome(), aluno.getLogin(), aluno.getMatricula(),
                aluno.getEmail(), aluno.getCursoId(), nomeDoCurso);
    }
}
