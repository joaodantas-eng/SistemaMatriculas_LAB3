package br.pucminas.matriculas.servico;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.LoginResposta;
import br.pucminas.matriculas.dto.UsuarioLogadoResposta;
import br.pucminas.matriculas.excecao.CredenciaisInvalidasExcecao;
import br.pucminas.matriculas.excecao.NaoEncontradoExcecao;
import br.pucminas.matriculas.excecao.RegraNegocioExcecao;
import br.pucminas.matriculas.modelo.Perfil;
import br.pucminas.matriculas.modelo.Usuario;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.ProfessorRepositorio;
import br.pucminas.matriculas.repositorio.SecretariaRepositorio;
import br.pucminas.matriculas.seguranca.ServicoToken;

@Service
public class ServicoAutenticacao {

    private final AlunoRepositorio alunos;
    private final ProfessorRepositorio professores;
    private final SecretariaRepositorio secretaria;
    private final PasswordEncoder codificadorSenha;
    private final ServicoToken servicoToken;

    public ServicoAutenticacao(AlunoRepositorio alunos, ProfessorRepositorio professores,
            SecretariaRepositorio secretaria, PasswordEncoder codificadorSenha, ServicoToken servicoToken) {
        this.alunos = alunos;
        this.professores = professores;
        this.secretaria = secretaria;
        this.codificadorSenha = codificadorSenha;
        this.servicoToken = servicoToken;
    }

    public LoginResposta entrar(String login, String senha) {
        Usuario usuario = buscarPorLogin(normalizarLogin(login))
                .filter(encontrado -> encontrado.validarSenha(senha, codificadorSenha))
                .orElseThrow(CredenciaisInvalidasExcecao::new);
        return new LoginResposta(servicoToken.gerar(usuario), usuario.getId(), usuario.getNome(), usuario.getPerfil());
    }

    public UsuarioLogadoResposta usuarioLogado(String id, Perfil perfil) {
        Optional<? extends Usuario> usuario = switch (perfil) {
            case ALUNO -> alunos.findById(id);
            case PROFESSOR -> professores.findById(id);
            case SECRETARIA -> secretaria.findById(id);
        };
        return usuario
                .map(encontrado -> new UsuarioLogadoResposta(encontrado.getId(), encontrado.getNome(),
                        encontrado.getLogin(), encontrado.getPerfil()))
                .orElseThrow(() -> new NaoEncontradoExcecao("Usuário não encontrado"));
    }

    public void garantirLoginDisponivel(String login, String idAtual) {
        buscarPorLogin(login)
                .filter(existente -> !existente.getId().equals(idAtual))
                .ifPresent(existente -> {
                    throw new RegraNegocioExcecao("O usuário de acesso \"" + login + "\" já está em uso");
                });
    }

    public static String normalizarLogin(String login) {
        return login == null ? null : login.trim().toLowerCase();
    }

    private Optional<Usuario> buscarPorLogin(String login) {
        return secretaria.findByLogin(login).<Usuario>map(usuario -> usuario)
                .or(() -> professores.findByLogin(login).map(usuario -> usuario))
                .or(() -> alunos.findByLogin(login).map(usuario -> usuario));
    }
}
