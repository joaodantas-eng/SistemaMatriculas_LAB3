import { useState } from 'react'
import { useDados } from '../../servicos/useDados.js'
import { nomesTipo } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import Etiqueta from '../../componentes/Etiqueta.jsx'

function AlunosDaTurma({ turmaId }) {
  const { dados: alunos, erro, carregando } = useDados(`/professor/turmas/${turmaId}/alunos`)
  if (carregando && !alunos) {
    return <p className="carregando">Carregando alunos…</p>
  }
  if (erro) {
    return <Aviso>{erro}</Aviso>
  }
  if (alunos.length === 0) {
    return <p className="nota">Nenhum aluno matriculado.</p>
  }
  return (
    <table className="tabela tabela-interna">
      <thead>
        <tr>
          <th>Matrícula</th>
          <th>Nome</th>
          <th>E-mail</th>
          <th>Tipo</th>
        </tr>
      </thead>
      <tbody>
        {alunos.map((aluno) => (
          <tr key={aluno.id}>
            <td>{aluno.matricula}</td>
            <td>{aluno.nome}</td>
            <td>{aluno.email}</td>
            <td>{nomesTipo[aluno.tipo]}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}

export default function TurmasProfessor() {
  const { dados: turmas, erro, carregando } = useDados('/professor/turmas')
  const [aberta, setAberta] = useState(null)

  if (carregando && !turmas) {
    return <p className="carregando">Carregando…</p>
  }

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Minhas turmas</h1>
          <p className="subtitulo">Veja quais alunos estão matriculados em cada disciplina.</p>
        </div>
      </div>
      <Aviso>{erro}</Aviso>
      {turmas?.length === 0 && <p className="vazio">Você ainda não tem turmas em nenhum currículo.</p>}
      <div className="lista-cartoes">
        {turmas?.map((turma) => (
          <article key={turma.id} className="cartao">
            <header className="cartao-cabecalho">
              <div>
                <h2>{turma.disciplina}</h2>
                <p className="subtitulo">{turma.codigo} · {turma.semestre} · {turma.inscritos} de 60 alunos</p>
              </div>
              <Etiqueta situacao={turma.situacao} />
            </header>
            <button
              type="button"
              className="botao"
              aria-expanded={aberta === turma.id}
              onClick={() => setAberta(aberta === turma.id ? null : turma.id)}
            >
              {aberta === turma.id ? 'Esconder alunos' : 'Ver alunos matriculados'}
            </button>
            {aberta === turma.id && <AlunosDaTurma turmaId={turma.id} />}
          </article>
        ))}
      </div>
    </>
  )
}
