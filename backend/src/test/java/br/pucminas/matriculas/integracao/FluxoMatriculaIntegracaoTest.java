package br.pucminas.matriculas.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import br.pucminas.matriculas.configuracao.ConfiguracaoRelogio;
import br.pucminas.matriculas.configuracao.DadosIniciais;
import br.pucminas.matriculas.modelo.Turma;

@SpringBootTest(properties = {
    "matriculas.jwt.segredo=segredo-dos-testes-com-mais-de-trinta-e-dois-caracteres",
    "matriculas.dados-exemplo=false",
    "matriculas.secretaria.login=secretaria",
    "matriculas.secretaria.senha=secretaria123"
})
@AutoConfigureMockMvc
@Import(MongoDeTeste.class)
class FluxoMatriculaIntegracaoTest {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private MongoTemplate mongo;

    @Autowired
    private DadosIniciais dadosIniciais;

    private String tokenSecretaria;
    private String cursoId;
    private String professorId;
    private final List<String> turmas = new ArrayList<>();
    private String curriculoId;

    @BeforeEach
    void prepararCurriculo() throws Exception {
        mongo.getCollectionNames().forEach(colecao -> mongo.getCollection(colecao).deleteMany(new Document()));
        dadosIniciais.run(null);
        tokenSecretaria = entrar("secretaria", "secretaria123");

        cursoId = id(enviar(post("/api/secretaria/cursos"), tokenSecretaria,
                "{\"nome\":\"Engenharia de Software\",\"creditos\":3200}").andExpect(status().isCreated()));
        professorId = id(enviar(post("/api/secretaria/professores"), tokenSecretaria,
                "{\"nome\":\"Ana Ribeiro\",\"login\":\"ana\",\"senha\":\"123456\",\"email\":\"ana@puc.br\"}")
                .andExpect(status().isCreated()));

        StringBuilder ofertas = new StringBuilder();
        for (int numero = 1; numero <= 7; numero++) {
            String disciplinaId = id(enviar(post("/api/secretaria/disciplinas"), tokenSecretaria,
                    "{\"codigo\":\"ES10" + numero + "\",\"nome\":\"Disciplina " + numero + "\",\"creditos\":4,\"cursoId\":\""
                            + cursoId + "\"}").andExpect(status().isCreated()));
            ofertas.append(numero > 1 ? "," : "")
                    .append("{\"disciplinaId\":\"").append(disciplinaId)
                    .append("\",\"professorId\":\"").append(professorId)
                    .append("\",\"valor\":").append(numero * 100).append("}");
        }
        LocalDateTime agora = LocalDateTime.now(ConfiguracaoRelogio.FUSO);
        String curriculo = enviar(post("/api/secretaria/curriculos"), tokenSecretaria,
                "{\"semestre\":\"2027/1\",\"cursoId\":\"" + cursoId + "\",\"inicioMatriculas\":\""
                        + agora.minusHours(1).format(FORMATO) + "\",\"fimMatriculas\":\""
                        + agora.plusDays(1).format(FORMATO) + "\",\"ofertas\":[" + ofertas + "]}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        curriculoId = JsonPath.read(curriculo, "$.id");
        turmas.clear();
        List<String> idsDasTurmas = JsonPath.read(curriculo, "$.turmas[*].id");
        turmas.addAll(idsDasTurmas);
    }

    @Test
    void exigeLoginEPerfilCorreto() throws Exception {
        mvc.perform(get("/api/secretaria/cursos")).andExpect(status().isUnauthorized());
        enviar(post("/api/autenticacao/login"), null, "{\"login\":\"secretaria\",\"senha\":\"errada\"}")
                .andExpect(status().isUnauthorized());
        String tokenAluno = criarAlunoEEntrar("lucas", "2027001", cursoId);
        mvc.perform(get("/api/secretaria/cursos").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/autenticacao/eu").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("ALUNO"));
    }

    @Test
    void respeitaQuatroObrigatoriasEDuasOptativas() throws Exception {
        String tokenAluno = criarAlunoEEntrar("lucas", "2027001", cursoId);
        for (int indice = 0; indice < 4; indice++) {
            matricular(tokenAluno, turmas.get(indice), "OBRIGATORIA").andExpect(status().isCreated());
        }
        matricular(tokenAluno, turmas.get(4), "OBRIGATORIA").andExpect(status().isUnprocessableContent());
        matricular(tokenAluno, turmas.get(4), "OPTATIVA").andExpect(status().isCreated());
        matricular(tokenAluno, turmas.get(5), "OPTATIVA").andExpect(status().isCreated());
        matricular(tokenAluno, turmas.get(6), "OPTATIVA").andExpect(status().isUnprocessableContent());
        matricular(tokenAluno, turmas.get(0), "OPTATIVA").andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/aluno/painel").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.obrigatoriasUsadas").value(4))
                .andExpect(jsonPath("$.optativasUsadas").value(2));
    }

    @Test
    void notificaCobrancaECancelaMatricula() throws Exception {
        String tokenAluno = criarAlunoEEntrar("lucas", "2027001", cursoId);
        String primeira = id(matricular(tokenAluno, turmas.get(0), "OBRIGATORIA").andExpect(status().isCreated()));
        matricular(tokenAluno, turmas.get(1), "OBRIGATORIA").andExpect(status().isCreated());

        String cobrancas = mvc.perform(get("/api/aluno/cobrancas").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itens.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        double total = ((Number) JsonPath.read(cobrancas, "$[0].valorTotal")).doubleValue();
        assertThat(total).isPositive();

        mvc.perform(delete("/api/aluno/matriculas/" + primeira).header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/aluno/cobrancas").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(jsonPath("$[0].itens.length()").value(1));
        mvc.perform(delete("/api/aluno/matriculas/" + primeira).header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void recusaTurmaDeOutroCurso() throws Exception {
        String outroCurso = id(enviar(post("/api/secretaria/cursos"), tokenSecretaria,
                "{\"nome\":\"Sistemas de Informação\",\"creditos\":3000}").andExpect(status().isCreated()));
        String tokenAluno = criarAlunoEEntrar("juliana", "2027009", outroCurso);
        matricular(tokenAluno, turmas.get(0), "OBRIGATORIA").andExpect(status().isUnprocessableContent());
    }

    @Test
    void encerraInscricoesAoAtingirSessentaAlunos() throws Exception {
        String turmaId = turmas.get(0);
        mongo.updateFirst(Query.query(Criteria.where("_id").is(turmaId)), Update.update("inscritos", 59), Turma.class);
        String tokenLucas = criarAlunoEEntrar("lucas", "2027001", cursoId);
        String tokenMariana = criarAlunoEEntrar("mariana", "2027002", cursoId);

        String matriculaLucas = id(matricular(tokenLucas, turmaId, "OBRIGATORIA").andExpect(status().isCreated()));
        assertThat(mongo.findById(turmaId, Turma.class).getSituacao().name()).isEqualTo("LOTADA");
        matricular(tokenMariana, turmaId, "OBRIGATORIA").andExpect(status().isUnprocessableContent());

        mvc.perform(delete("/api/aluno/matriculas/" + matriculaLucas).header("Authorization", "Bearer " + tokenLucas))
                .andExpect(status().isNoContent());
        assertThat(mongo.findById(turmaId, Turma.class).getSituacao().name()).isEqualTo("ABERTA");
        matricular(tokenMariana, turmaId, "OBRIGATORIA").andExpect(status().isCreated());
    }

    @Test
    void encerramentoAtivaTurmasComTresAlunosECancelaAsDemais() throws Exception {
        List<String> tokens = List.of(
                criarAlunoEEntrar("lucas", "2027001", cursoId),
                criarAlunoEEntrar("mariana", "2027002", cursoId),
                criarAlunoEEntrar("pedro", "2027003", cursoId));
        for (String token : tokens) {
            matricular(token, turmas.get(0), "OBRIGATORIA").andExpect(status().isCreated());
        }
        matricular(tokens.getFirst(), turmas.get(1), "OBRIGATORIA").andExpect(status().isCreated());

        String tokenProfessor = entrar("ana", "123456");
        mvc.perform(get("/api/professor/turmas/" + turmas.get(0) + "/alunos")
                        .header("Authorization", "Bearer " + tokenProfessor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        enviar(post("/api/secretaria/curriculos/" + curriculoId + "/encerramento"), tokenSecretaria, "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.turmasAtivas").value(1))
                .andExpect(jsonPath("$.turmasCanceladas").value(6))
                .andExpect(jsonPath("$.matriculasCanceladas").value(1));

        assertThat(mongo.findById(turmas.get(0), Turma.class).getSituacao().name()).isEqualTo("ATIVA");
        assertThat(mongo.findById(turmas.get(1), Turma.class).getSituacao().name()).isEqualTo("CANCELADA");
        mvc.perform(get("/api/aluno/cobrancas").header("Authorization", "Bearer " + tokens.getFirst()))
                .andExpect(jsonPath("$[0].itens.length()").value(1));
        matricular(tokens.get(1), turmas.get(2), "OBRIGATORIA").andExpect(status().isUnprocessableContent());
    }

    private String criarAlunoEEntrar(String login, String matricula, String idCurso) throws Exception {
        enviar(post("/api/secretaria/alunos"), tokenSecretaria,
                "{\"nome\":\"Aluno " + login + "\",\"login\":\"" + login + "\",\"senha\":\"123456\",\"matricula\":\""
                        + matricula + "\",\"email\":\"" + login + "@puc.br\",\"cursoId\":\"" + idCurso + "\"}")
                .andExpect(status().isCreated());
        return entrar(login, "123456");
    }

    private ResultActions matricular(String token, String turmaId, String tipo) throws Exception {
        return enviar(post("/api/aluno/matriculas"), token, "{\"turmaId\":\"" + turmaId + "\",\"tipo\":\"" + tipo + "\"}");
    }

    private String entrar(String login, String senha) throws Exception {
        String resposta = enviar(post("/api/autenticacao/login"), null,
                "{\"login\":\"" + login + "\",\"senha\":\"" + senha + "\"}")
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    private ResultActions enviar(MockHttpServletRequestBuilder requisicao,
            String token, String corpo) throws Exception {
        requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
        if (token != null) {
            requisicao.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(requisicao);
    }

    private static String id(ResultActions resultado) throws Exception {
        return JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
    }
}
