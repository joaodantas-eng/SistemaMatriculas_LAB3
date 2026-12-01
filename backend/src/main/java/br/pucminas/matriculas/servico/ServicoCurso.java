package br.pucminas.matriculas.servico;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CursoRequisicao;
import br.pucminas.matriculas.dto.CursoResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Curso;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.CurriculoRepositorio;
import br.pucminas.matriculas.repositorio.CursoRepositorio;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;

@Service
public class ServicoCurso {

    private final CursoRepositorio cursos;
    private final DisciplinaRepositorio disciplinas;
    private final AlunoRepositorio alunos;
    private final CurriculoRepositorio curriculos;

    public ServicoCurso(CursoRepositorio cursos, DisciplinaRepositorio disciplinas, AlunoRepositorio alunos,
            CurriculoRepositorio curriculos) {
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.alunos = alunos;
        this.curriculos = curriculos;
    }

    public List<CursoResposta> listar() {
        return cursos.findAllByOrderByNomeAsc().stream().map(this::paraResposta).toList();
    }

    public Curso buscar(String id) {
        return cursos.findById(id).orElseThrow(() -> new NaoEncontradoExcecao("Curso não encontrado"));
    }

    public CursoResposta criar(CursoRequisicao requisicao) {
        String nome = requisicao.nome().trim();
        if (cursos.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioExcecao("Já existe um curso com esse nome");
        }
        return paraResposta(cursos.save(new Curso(nome, requisicao.creditos())));
    }

    public CursoResposta atualizar(String id, CursoRequisicao requisicao) {
        Curso curso = buscar(id);
        String nome = requisicao.nome().trim();
        if (!curso.getNome().equalsIgnoreCase(nome) && cursos.existsByNomeIgnoreCase(nome)) {
            throw new RegraNegocioExcecao("Já existe um curso com esse nome");
        }
        curso.setNome(nome);
        curso.setCreditos(requisicao.creditos());
        return paraResposta(cursos.save(curso));
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (disciplinas.existsByCursoId(id) || alunos.existsByCursoId(id) || curriculos.existsByCursoId(id)) {
            throw new RegraNegocioExcecao("O curso tem disciplinas, alunos ou currículos e não pode ser excluído");
        }
        cursos.delete(curso);
    }

    private CursoResposta paraResposta(Curso curso) {
        long totalDisciplinas = disciplinas.countByCursoId(curso.getId());
        return new CursoResposta(curso.getId(), curso.getNome(), curso.getCreditos(), totalDisciplinas);
    }
}
