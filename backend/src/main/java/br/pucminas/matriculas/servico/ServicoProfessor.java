package br.pucminas.matriculas.servico;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.ProfessorRequisicao;
import br.pucminas.matriculas.dto.ProfessorResposta;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Professor;
import br.pucminas.matriculas.repositorio.ProfessorRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;

@Service
public class ServicoProfessor {

    private final ProfessorRepositorio professores;
    private final TurmaRepositorio turmas;
    private final ServicoAutenticacao servicoAutenticacao;
    private final PasswordEncoder codificadorSenha;

    public ServicoProfessor(ProfessorRepositorio professores, TurmaRepositorio turmas,
            ServicoAutenticacao servicoAutenticacao, PasswordEncoder codificadorSenha) {
        this.professores = professores;
        this.turmas = turmas;
        this.servicoAutenticacao = servicoAutenticacao;
        this.codificadorSenha = codificadorSenha;
    }

    public List<ProfessorResposta> listar() {
        return professores.findAllByOrderByNomeAsc().stream().map(ServicoProfessor::paraResposta).toList();
    }

    public Professor buscar(String id) {
        return professores.findById(id).orElseThrow(() -> new NaoEncontradoExcecao("Professor não encontrado"));
    }

    public ProfessorResposta criar(ProfessorRequisicao requisicao) {
        if (requisicao.senha() == null || requisicao.senha().isBlank()) {
            throw new RegraNegocioExcecao("Informe a senha do professor");
        }
        String login = ServicoAutenticacao.normalizarLogin(requisicao.login());
        servicoAutenticacao.garantirLoginDisponivel(login, null);
        Professor professor = new Professor(requisicao.nome().trim(), login, requisicao.email(), requisicao.titulacao());
        professor.definirSenha(requisicao.senha(), codificadorSenha);
        return paraResposta(professores.save(professor));
    }

    public ProfessorResposta atualizar(String id, ProfessorRequisicao requisicao) {
        Professor professor = buscar(id);
        String login = ServicoAutenticacao.normalizarLogin(requisicao.login());
        servicoAutenticacao.garantirLoginDisponivel(login, id);
        professor.setNome(requisicao.nome().trim());
        professor.setLogin(login);
        professor.setEmail(requisicao.email());
        professor.setTitulacao(requisicao.titulacao());
        if (requisicao.senha() != null && !requisicao.senha().isBlank()) {
            professor.definirSenha(requisicao.senha(), codificadorSenha);
        }
        return paraResposta(professores.save(professor));
    }

    public void excluir(String id) {
        Professor professor = buscar(id);
        if (turmas.existsByProfessorId(id)) {
            throw new RegraNegocioExcecao("O professor já leciona turmas de um currículo e não pode ser excluído");
        }
        professores.delete(professor);
    }

    private static ProfessorResposta paraResposta(Professor professor) {
        return new ProfessorResposta(professor.getId(), professor.getNome(), professor.getLogin(),
                professor.getEmail(), professor.getTitulacao());
    }
}
