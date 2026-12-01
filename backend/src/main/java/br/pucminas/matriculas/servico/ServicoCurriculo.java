package br.pucminas.matriculas.servico;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CurriculoRequisicao;
import br.pucminas.matriculas.dto.CurriculoResposta;
import br.pucminas.matriculas.dto.EncerramentoResposta;
import br.pucminas.matriculas.dto.OfertaRequisicao;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Curriculo;
import br.pucminas.matriculas.modelo.Curso;
import br.pucminas.matriculas.modelo.Disciplina;
import br.pucminas.matriculas.modelo.Matricula;
import br.pucminas.matriculas.modelo.PeriodoMatricula;
import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.modelo.SituacaoTurma;
import br.pucminas.matriculas.modelo.Turma;
import br.pucminas.matriculas.repositorio.CurriculoRepositorio;
import br.pucminas.matriculas.repositorio.CursoRepositorio;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;
import br.pucminas.matriculas.repositorio.MatriculaRepositorio;
import br.pucminas.matriculas.repositorio.ProfessorRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;
import br.pucminas.matriculas.repositorio.VagasTurma;

@Service
public class ServicoCurriculo {

    private final CurriculoRepositorio curriculos;
    private final CursoRepositorio cursos;
    private final DisciplinaRepositorio disciplinas;
    private final ProfessorRepositorio professores;
    private final TurmaRepositorio turmas;
    private final MatriculaRepositorio matriculas;
    private final VagasTurma vagasTurma;
    private final MontadorTurmas montadorTurmas;
    private final ServicoCobrancas servicoCobrancas;
    private final Clock relogio;

    public ServicoCurriculo(CurriculoRepositorio curriculos, CursoRepositorio cursos, DisciplinaRepositorio disciplinas,
            ProfessorRepositorio professores, TurmaRepositorio turmas, MatriculaRepositorio matriculas,
            VagasTurma vagasTurma, MontadorTurmas montadorTurmas, ServicoCobrancas servicoCobrancas, Clock relogio) {
        this.curriculos = curriculos;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.professores = professores;
        this.turmas = turmas;
        this.matriculas = matriculas;
        this.vagasTurma = vagasTurma;
        this.montadorTurmas = montadorTurmas;
        this.servicoCobrancas = servicoCobrancas;
        this.relogio = relogio;
    }

    public List<CurriculoResposta> listar() {
        Map<String, String> nomesDosCursos = cursos.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome));
        return curriculos.findAllByOrderBySemestreDesc().stream()
                .map(curriculo -> paraResposta(curriculo, nomesDosCursos.get(curriculo.getCursoId()), false))
                .toList();
    }

    public CurriculoResposta detalhar(String id) {
        Curriculo curriculo = buscar(id);
        return paraResposta(curriculo, nomeDoCurso(curriculo.getCursoId()), true);
    }

    public CurriculoResposta gerar(CurriculoRequisicao requisicao) {
        Curso curso = cursos.findById(requisicao.cursoId())
                .orElseThrow(() -> new NaoEncontradoExcecao("Curso não encontrado"));
        if (!requisicao.fimMatriculas().isAfter(requisicao.inicioMatriculas())) {
            throw new RegraNegocioExcecao("O fim do período de matrículas precisa ser depois do início");
        }
        if (curriculos.existsBySemestreAndCursoId(requisicao.semestre(), curso.getId())) {
            throw new RegraNegocioExcecao("Já existe um currículo de " + curso.getNome() + " para " + requisicao.semestre());
        }
        validarOfertas(requisicao.ofertas(), curso);

        Curriculo curriculo = curriculos.save(new Curriculo(requisicao.semestre(), curso.getId(),
                new PeriodoMatricula(requisicao.inicioMatriculas(), requisicao.fimMatriculas())));
        List<Turma> novasTurmas = requisicao.ofertas().stream()
                .map(oferta -> new Turma(curriculo, oferta.disciplinaId(), oferta.professorId(), oferta.valor()))
                .toList();
        turmas.saveAll(novasTurmas);
        return paraResposta(curriculo, curso.getNome(), true);
    }

    public EncerramentoResposta encerrarPeriodo(String id) {
        Curriculo curriculo = buscar(id);
        if (curriculo.estaEncerrado()) {
            throw new RegraNegocioExcecao("O período de matrículas deste currículo já foi encerrado");
        }
        LocalDateTime agora = LocalDateTime.now(relogio);
        curriculo.encerrar(agora);
        curriculos.save(curriculo);

        int ativas = 0;
        int canceladas = 0;
        int matriculasCanceladas = 0;
        Set<String> alunosAfetados = new HashSet<>();
        for (Turma turma : turmas.findByCurriculoId(id)) {
            SituacaoTurma resultado = turma.resultadoDoPeriodo();
            vagasTurma.definirSituacao(turma.getId(), resultado);
            if (resultado == SituacaoTurma.ATIVA) {
                ativas++;
                continue;
            }
            canceladas++;
            for (Matricula matricula : matriculas.findByTurmaIdAndSituacao(turma.getId(), SituacaoMatricula.ATIVA)) {
                matricula.cancelarPorDisciplinaCancelada(agora);
                matriculas.save(matricula);
                alunosAfetados.add(matricula.getAlunoId());
                matriculasCanceladas++;
            }
        }
        alunosAfetados.forEach(alunoId -> servicoCobrancas.notificarMatriculasDoSemestre(alunoId, curriculo.getSemestre()));
        return new EncerramentoResposta(ativas, canceladas, matriculasCanceladas);
    }

    public Curriculo buscar(String id) {
        return curriculos.findById(id).orElseThrow(() -> new NaoEncontradoExcecao("Currículo não encontrado"));
    }

    public CurriculoResposta paraResposta(Curriculo curriculo, String nomeDoCurso, boolean comTurmas) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        return new CurriculoResposta(
                curriculo.getId(),
                curriculo.getSemestre(),
                curriculo.getCursoId(),
                nomeDoCurso,
                curriculo.getPeriodoMatricula().getInicio(),
                curriculo.getPeriodoMatricula().getFim(),
                curriculo.getSituacao(),
                curriculo.aceitaMatriculas(agora),
                comTurmas ? montadorTurmas.montar(turmas.findByCurriculoId(curriculo.getId())) : List.of());
    }

    public String nomeDoCurso(String cursoId) {
        return cursos.findById(cursoId).map(Curso::getNome).orElse("");
    }

    private void validarOfertas(List<OfertaRequisicao> ofertas, Curso curso) {
        Set<String> idsDisciplinas = new LinkedHashSet<>();
        for (OfertaRequisicao oferta : ofertas) {
            if (!idsDisciplinas.add(oferta.disciplinaId())) {
                throw new RegraNegocioExcecao("Uma disciplina aparece mais de uma vez no currículo");
            }
        }
        Map<String, Disciplina> disciplinasPorId = disciplinas.findAllById(idsDisciplinas).stream()
                .collect(Collectors.toMap(Disciplina::getId, disciplina -> disciplina));
        for (String disciplinaId : idsDisciplinas) {
            Disciplina disciplina = disciplinasPorId.get(disciplinaId);
            if (disciplina == null) {
                throw new NaoEncontradoExcecao("Disciplina não encontrada");
            }
            if (!disciplina.getCursoId().equals(curso.getId())) {
                throw new RegraNegocioExcecao("A disciplina " + disciplina.getNome() + " não pertence ao curso " + curso.getNome());
            }
        }
        Set<String> idsProfessores = ofertas.stream().map(OfertaRequisicao::professorId).collect(Collectors.toSet());
        long encontrados = professores.findAllById(idsProfessores).size();
        if (encontrados != idsProfessores.size()) {
            throw new NaoEncontradoExcecao("Professor não encontrado");
        }
    }
}
