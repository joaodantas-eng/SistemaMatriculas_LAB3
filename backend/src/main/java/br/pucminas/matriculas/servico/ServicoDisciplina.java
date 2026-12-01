package br.pucminas.matriculas.servico;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.DisciplinaRequisicao;
import br.pucminas.matriculas.dto.DisciplinaResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Curso;
import br.pucminas.matriculas.modelo.Disciplina;
import br.pucminas.matriculas.repositorio.CursoRepositorio;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;

@Service
public class ServicoDisciplina {

    private final DisciplinaRepositorio disciplinas;
    private final CursoRepositorio cursos;
    private final TurmaRepositorio turmas;

    public ServicoDisciplina(DisciplinaRepositorio disciplinas, CursoRepositorio cursos, TurmaRepositorio turmas) {
        this.disciplinas = disciplinas;
        this.cursos = cursos;
        this.turmas = turmas;
    }

    public List<DisciplinaResposta> listar(String cursoId) {
        List<Disciplina> lista = cursoId == null || cursoId.isBlank()
                ? disciplinas.findAllByOrderByNomeAsc()
                : disciplinas.findByCursoIdOrderByNomeAsc(cursoId);
        Map<String, String> nomesDosCursos = cursos.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        return lista.stream()
                .map(disciplina -> paraResposta(disciplina, nomesDosCursos.get(disciplina.getCursoId())))
                .toList();
    }

    public DisciplinaResposta criar(DisciplinaRequisicao requisicao) {
        Curso curso = buscarCurso(requisicao.cursoId());
        String codigo = requisicao.codigo().trim().toUpperCase();
        if (disciplinas.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioExcecao("Já existe uma disciplina com o código " + codigo);
        }
        Disciplina disciplina = new Disciplina(codigo, requisicao.nome().trim(), requisicao.creditos(), curso.getId());
        return paraResposta(disciplinas.save(disciplina), curso.getNome());
    }

    public DisciplinaResposta atualizar(String id, DisciplinaRequisicao requisicao) {
        Disciplina disciplina = buscar(id);
        Curso curso = buscarCurso(requisicao.cursoId());
        String codigo = requisicao.codigo().trim().toUpperCase();
        if (!disciplina.getCodigo().equalsIgnoreCase(codigo) && disciplinas.existsByCodigoIgnoreCase(codigo)) {
            throw new RegraNegocioExcecao("Já existe uma disciplina com o código " + codigo);
        }
        if (!disciplina.getCursoId().equals(curso.getId()) && turmas.existsByDisciplinaId(id)) {
            throw new RegraNegocioExcecao("A disciplina já foi oferecida em um currículo e não pode mudar de curso");
        }
        disciplina.setCodigo(codigo);
        disciplina.setNome(requisicao.nome().trim());
        disciplina.setCreditos(requisicao.creditos());
        disciplina.setCursoId(curso.getId());
        return paraResposta(disciplinas.save(disciplina), curso.getNome());
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (turmas.existsByDisciplinaId(id)) {
            throw new RegraNegocioExcecao("A disciplina já foi oferecida em um currículo e não pode ser excluída");
        }
        disciplinas.delete(disciplina);
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> new NaoEncontradoExcecao("Disciplina não encontrada"));
    }

    private Curso buscarCurso(String cursoId) {
        return cursos.findById(cursoId).orElseThrow(() -> new NaoEncontradoExcecao("Curso não encontrado"));
    }

    private static DisciplinaResposta paraResposta(Disciplina disciplina, String nomeDoCurso) {
        return new DisciplinaResposta(disciplina.getId(), disciplina.getCodigo(), disciplina.getNome(),
                disciplina.getCreditos(), disciplina.getCursoId(), nomeDoCurso);
    }
}
