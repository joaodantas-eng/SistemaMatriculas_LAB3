package br.pucminas.matriculas.controlador;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.LoginRequisicao;
import br.pucminas.matriculas.dto.LoginResposta;
import br.pucminas.matriculas.dto.UsuarioLogadoResposta;
import br.pucminas.matriculas.modelo.Perfil;
import br.pucminas.matriculas.seguranca.ServicoToken;
import br.pucminas.matriculas.servico.ServicoAutenticacao;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/autenticacao")
public class AutenticacaoControlador {

    private final ServicoAutenticacao servicoAutenticacao;

    public AutenticacaoControlador(ServicoAutenticacao servicoAutenticacao) {
        this.servicoAutenticacao = servicoAutenticacao;
    }

    @PostMapping("/login")
    public LoginResposta entrar(@Valid @RequestBody LoginRequisicao requisicao) {
        return servicoAutenticacao.entrar(requisicao.login(), requisicao.senha());
    }

    @GetMapping("/eu")
    public UsuarioLogadoResposta eu(@AuthenticationPrincipal Jwt token) {
        Perfil perfil = Perfil.valueOf(token.getClaimAsString(ServicoToken.CLAIM_PERFIL));
        return servicoAutenticacao.usuarioLogado(token.getSubject(), perfil);
    }
}
