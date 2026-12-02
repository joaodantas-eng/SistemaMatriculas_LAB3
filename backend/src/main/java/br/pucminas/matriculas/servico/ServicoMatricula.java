package br.pucminas.matriculas.servico;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.CurriculoResposta;
import br.pucminas.matriculas.dto.MatriculaResposta;
import br.pucminas.matriculas.dto.PainelMatriculaResposta;
import br.pucminas.matriculas.dto.TurmaResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Aluno;
import br.pucminas.matriculas.modelo.Curriculo;
import br.pucminas.matriculas.modelo.Matricula;
import br.pucminas.matriculas.modelo.SituacaoCurriculo;
import br.pucminas.matriculas.modelo.SituacaoMatricula;
import br.pucminas.matriculas.modelo.TipoMatricula;
import br.pucminas.matriculas.modelo.Turma;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.CurriculoRepositorio;
import br.pucminas.matriculas.repositorio.MatriculaRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;
import br.pucminas.matriculas.repositorio.VagasTurma;

@Service
public class ServicoMatricula {

    private final AlunoRepositorio alunos;
    private final CurriculoRepositorio curriculos;
    private final TurmaRepositorio turmas;
    private final MatriculaRepositorio matriculas;
    private final VagasTurma vagasTurma;
    private final MontadorTurmas montadorTurmas;
    private final ServicoCurriculo servicoCurriculo;
    private final ServicoCobrancas servicoCobrancas;
    private final Clock relogio;

    public ServicoMatricula(AlunoRepositorio alunos, CurriculoRepositorio curriculos, TurmaRepositorio turmas,
            MatriculaRepositorio matriculas, VagasTurma vagasTurma, MontadorTurmas montadorTurmas,
            ServicoCurriculo servicoCurriculo, ServicoCobrancas servicoCobrancas, Clock relogio) {
        this.alunos = alunos;
        this.curriculos = curriculos;
        this.turmas = turmas;
        this.matriculas = matriculas;
        this.vagasTurma = vagasTurma;
        this.montadorTurmas = montadorTurmas;
        this.servicoCurriculo = servicoCurriculo;
        this.servicoCobrancas = servicoCobrancas;
        this.relogio = relogio;
    }

    public PainelMatriculaResposta painel(String alunoId) {
        Aluno aluno = buscarAluno(alunoId);
        Curriculo curriculo = curriculos
                .findFirstByCursoIdAndSituacaoOrderBySemestreDesc(aluno.getCursoId(), SituacaoCurriculo.ABERTO)
                .orElse(null);
        if (curriculo == null) {
            return new PainelMatriculaResposta(null, List.of(), 0, 0,
                    TipoMatricula.OBRIGATORIA.getLimitePorSemestre(), TipoMatricula.OPTATIVA.getLimitePorSemestre());
        }
        CurriculoResposta oferta = servicoCurriculo.paraResposta(curriculo,
                servicoCurriculo.nomeDoCurso(curriculo.getCursoId()), true);
        List<Matricula> ativas = matriculas.findByAlunoIdAndSemestreAndSituacao(alunoId, curriculo.getSemestre(),
                SituacaoMatricula.ATIVA);
        return new PainelMatriculaResposta(
                oferta,
                paraRespostas(ativas),
                contar(ativas, TipoMatricula.OBRIGATORIA),
                contar(ativas, TipoMatricula.OPTATIVA),
                TipoMatricula.OBRIGATORIA.getLimitePorSemestre(),
                TipoMatricula.OPTATIVA.getLimitePorSemestre());
    }

    public List<MatriculaResposta> historico(String alunoId) {
        return paraRespostas(matriculas.findByAlunoIdOrderByRealizadaEmDesc(alunoId));
    }

    public MatriculaResposta matricular(String alunoId, String turmaId, TipoMatricula tipo) {
        Aluno aluno = buscarAluno(alunoId);
        Turma turma = turmas.findById(turmaId).orElseThrow(() -> new NaoEncontradoExcecao("Turma não encontrada"));
        Curriculo curriculo = servicoCurriculo.buscar(turma.getCurriculoId());
        LocalDateTime agora = LocalDateTime.now(relogio);

        garantirPeriodoAberto(curriculo, agora);
        if (!aluno.pertenceAoCurso(turma.getCursoId())) {
            throw new RegraNegocioExcecao("Esta disciplina não é oferecida para o seu curso");
        }
        if (matriculas.existsByAlunoIdAndTurmaIdAndSituacao(alunoId, turmaId, SituacaoMatricula.ATIVA)) {
            throw new RegraNegocioExcecao("Você já está matriculado nesta disciplina");
        }
        long usadas = matriculas.countByAlunoIdAndSemestreAndTipoAndSituacao(alunoId, turma.getSemestre(), tipo,
                SituacaoMatricula.ATIVA);
        if (usadas >= tipo.getLimitePorSemestre()) {
            throw new RegraNegocioExcecao(tipo == TipoMatricula.OBRIGATORIA
                    ? "Você já escolheu as " + tipo.getLimitePorSemestre() + " disciplinas obrigatórias (1ª opção) do semestre"
                    : "Você já escolheu as " + tipo.getLimitePorSemestre() + " disciplinas optativas do semestre");
        }
        Turma turmaComVaga = vagasTurma.ocuparVaga(turmaId)
                .orElseThrow(() -> new RegraNegocioExcecao(
                        "As inscrições desta disciplina estão encerradas (limite de " + Turma.MAXIMO_ALUNOS + " alunos)"));

        Matricula matricula = matriculas.save(new Matricula(alunoId, turmaComVaga, tipo, agora));
        servicoCobrancas.notificarMatriculasDoSemestre(alunoId, turma.getSemestre());
        return paraResposta(matricula, montadorTurmas.montar(turmaComVaga));
    }

    public void cancelar(String alunoId, String matriculaId) {
        Matricula matricula = matriculas.findById(matriculaId)
                .filter(encontrada -> encontrada.getAlunoId().equals(alunoId))
                .orElseThrow(() -> new NaoEncontradoExcecao("Matrícula não encontrada"));
        if (!matricula.estaAtiva()) {
            throw new RegraNegocioExcecao("Esta matrícula já foi cancelada");
        }
        Turma turma = turmas.findById(matricula.getTurmaId())
                .orElseThrow(() -> new NaoEncontradoExcecao("Turma não encontrada"));
        LocalDateTime agora = LocalDateTime.now(relogio);
        garantirPeriodoAberto(servicoCurriculo.buscar(turma.getCurriculoId()), agora);

        matricula.cancelar(agora);
        matriculas.save(matricula);
        vagasTurma.liberarVaga(turma.getId());
        servicoCobrancas.notificarMatriculasDoSemestre(alunoId, matricula.getSemestre());
    }

    private static void garantirPeriodoAberto(Curriculo curriculo, LocalDateTime agora) {
        if (!curriculo.aceitaMatriculas(agora)) {
            throw new RegraNegocioExcecao("Fora do período de matrículas do semestre " + curriculo.getSemestre());
        }
    }

    private Aluno buscarAluno(String alunoId) {
        return alunos.findById(alunoId).orElseThrow(() -> new NaoEncontradoExcecao("Aluno não encontrado"));
    }

    private static long contar(List<Matricula> ativas, TipoMatricula tipo) {
        return ativas.stream().filter(matricula -> matricula.getTipo() == tipo).count();
    }

    private List<MatriculaResposta> paraRespostas(List<Matricula> lista) {
        List<Turma> turmasDasMatriculas = turmas.findAllById(lista.stream().map(Matricula::getTurmaId).distinct().toList());
        Map<String, TurmaResposta> turmasPorId = montadorTurmas.montar(turmasDasMatriculas).stream()
                .collect(Collectors.toMap(TurmaResposta::id, Function.identity()));
        return lista.stream()
                .map(matricula -> paraResposta(matricula, turmasPorId.get(matricula.getTurmaId())))
                .toList();
    }

    private static MatriculaResposta paraResposta(Matricula matricula, TurmaResposta turma) {
        return new MatriculaResposta(matricula.getId(), matricula.getSemestre(), matricula.getTipo(),
                matricula.getSituacao(), matricula.getRealizadaEm(), matricula.getCanceladaEm(), turma);
    }
}
