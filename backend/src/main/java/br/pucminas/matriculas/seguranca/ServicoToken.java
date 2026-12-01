package br.pucminas.matriculas.seguranca;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.modelo.Usuario;

@Service
public class ServicoToken {

    public static final Duration VALIDADE = Duration.ofHours(8);
    public static final String CLAIM_PERFIL = "perfil";
    public static final String CLAIM_NOME = "nome";

    private final JwtEncoder codificador;
    private final Clock relogio;

    public ServicoToken(JwtEncoder codificador, Clock relogio) {
        this.codificador = codificador;
        this.relogio = relogio;
    }

    public String gerar(Usuario usuario) {
        Instant agora = relogio.instant();
        JwtClaimsSet dados = JwtClaimsSet.builder()
                .subject(usuario.getId())
                .issuedAt(agora)
                .expiresAt(agora.plus(VALIDADE))
                .claim(CLAIM_PERFIL, usuario.getPerfil().name())
                .claim(CLAIM_NOME, usuario.getNome())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return codificador.encode(JwtEncoderParameters.from(cabecalho, dados)).getTokenValue();
    }
}
