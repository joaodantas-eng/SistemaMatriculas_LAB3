package br.pucminas.matriculas.configuracao;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.modelo.Aluno;
import br.pucminas.matriculas.modelo.Curriculo;
import br.pucminas.matriculas.modelo.Curso;
import br.pucminas.matriculas.modelo.Disciplina;
import br.pucminas.matriculas.modelo.PeriodoMatricula;
import br.pucminas.matriculas.modelo.Professor;
import br.pucminas.matriculas.modelo.Secretaria;
import br.pucminas.matriculas.modelo.Turma;
import br.pucminas.matriculas.modelo.Usuario;
import br.pucminas.matriculas.repositorio.AlunoRepositorio;
import br.pucminas.matriculas.repositorio.CurriculoRepositorio;
import br.pucminas.matriculas.repositorio.CursoRepositorio;
import br.pucminas.matriculas.repositorio.DisciplinaRepositorio;
import br.pucminas.matriculas.repositorio.ProfessorRepositorio;
import br.pucminas.matriculas.repositorio.SecretariaRepositorio;
import br.pucminas.matriculas.repositorio.TurmaRepositorio;

@Component
public class DadosIniciais implements ApplicationRunner {

    private static final String SENHA_EXEMPLO = "123456";

    private final SecretariaRepositorio secretaria;
    private final CursoRepositorio cursos;
    private final DisciplinaRepositorio disciplinas;
    private final ProfessorRepositorio professores;
    private final AlunoRepositorio alunos;
    private final CurriculoRepositorio curriculos;
    private final TurmaRepositorio turmas;
    private final PasswordEncoder codificadorSenha;
    private final Clock relogio;
    private final String loginSecretaria;
    private final String senhaSecretaria;
    private final boolean criarDadosExemplo;

    public DadosIniciais(SecretariaRepositorio secretaria, CursoRepositorio cursos, DisciplinaRepositorio disciplinas,
            ProfessorRepositorio professores, AlunoRepositorio alunos, CurriculoRepositorio curriculos,
            TurmaRepositorio turmas, PasswordEncoder codificadorSenha, Clock relogio,
            @Value("${matriculas.secretaria.login}") String loginSecretaria,
            @Value("${matriculas.secretaria.senha}") String senhaSecretaria,
            @Value("${matriculas.dados-exemplo}") boolean criarDadosExemplo) {
        this.secretaria = secretaria;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.professores = professores;
        this.alunos = alunos;
        this.curriculos = curriculos;
        this.turmas = turmas;
        this.codificadorSenha = codificadorSenha;
        this.relogio = relogio;
        this.loginSecretaria = loginSecretaria;
        this.senhaSecretaria = senhaSecretaria;
        this.criarDadosExemplo = criarDadosExemplo;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        if (secretaria.count() == 0) {
            Secretaria usuario = new Secretaria("Secretaria Acadêmica", loginSecretaria.trim().toLowerCase(), "Registro Acadêmico");
            usuario.definirSenha(senhaSecretaria, codificadorSenha);
            secretaria.save(usuario);
        }
        if (criarDadosExemplo && cursos.count() == 0) {
            criarDadosExemplo();
        }
    }

    private void criarDadosExemplo() {
        Curso engenharia = cursos.save(new Curso("Engenharia de Software", 3200));
        Curso sistemas = cursos.save(new Curso("Sistemas de Informação", 3000));

        List<Disciplina> disciplinasEngenharia = disciplinas.saveAll(List.of(
                new Disciplina("ES201", "Desenvolvimento e Integração de Aplicações Web", 4, engenharia.getId()),
                new Disciplina("ES202", "Algoritmos e Estruturas de Dados II", 4, engenharia.getId()),
                new Disciplina("ES203", "Banco de Dados", 4, engenharia.getId()),
                new Disciplina("ES204", "Modelagem de Software", 4, engenharia.getId()),
                new Disciplina("ES205", "Arquitetura de Computadores", 2, engenharia.getId()),
                new Disciplina("ES206", "Interação Humano-Computador", 2, engenharia.getId()),
                new Disciplina("ES207", "Empreendedorismo", 2, engenharia.getId())));
        disciplinas.saveAll(List.of(
                new Disciplina("SI201", "Sistemas Operacionais", 4, sistemas.getId()),
                new Disciplina("SI202", "Gestão de Projetos", 4, sistemas.getId())));

        List<Professor> docentes = professores.saveAll(List.of(
                comSenha(new Professor("Ana Carolina Ribeiro", "ana.ribeiro", "ana.ribeiro@pucminas.br", "Doutora")),
                comSenha(new Professor("Carlos Eduardo Lima", "carlos.lima", "carlos.lima@pucminas.br", "Mestre")),
                comSenha(new Professor("Fernanda Souza", "fernanda.souza", "fernanda.souza@pucminas.br", "Doutora"))));

        alunos.saveAll(List.of(
                comSenha(new Aluno("Lucas Martins", "lucas", "2027001", "lucas@sga.pucminas.br", engenharia.getId())),
                comSenha(new Aluno("Mariana Alves", "mariana", "2027002", "mariana@sga.pucminas.br", engenharia.getId())),
                comSenha(new Aluno("Pedro Henrique Costa", "pedro", "2027003", "pedro@sga.pucminas.br", engenharia.getId())),
                comSenha(new Aluno("Juliana Pereira", "juliana", "2027004", "juliana@sga.pucminas.br", sistemas.getId()))));

        LocalDate hoje = LocalDate.now(relogio);
        Curriculo curriculo = curriculos.save(new Curriculo(semestreSeguinte(hoje), engenharia.getId(),
                new PeriodoMatricula(LocalDateTime.of(hoje.minusDays(1), LocalTime.MIN),
                        LocalDateTime.of(hoje.plusDays(14), LocalTime.of(23, 59)))));
        BigDecimal[] valores = {
            new BigDecimal("780.00"), new BigDecimal("780.00"), new BigDecimal("780.00"), new BigDecimal("780.00"),
            new BigDecimal("390.00"), new BigDecimal("390.00"), new BigDecimal("390.00")
        };
        for (int indice = 0; indice < disciplinasEngenharia.size(); indice++) {
            Professor professor = docentes.get(indice % docentes.size());
            turmas.save(new Turma(curriculo, disciplinasEngenharia.get(indice).getId(), professor.getId(), valores[indice]));
        }
    }

    private static String semestreSeguinte(LocalDate hoje) {
        return hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1";
    }

    private <T extends Usuario> T comSenha(T usuario) {
        usuario.definirSenha(SENHA_EXEMPLO, codificadorSenha);
        return usuario;
    }
}
