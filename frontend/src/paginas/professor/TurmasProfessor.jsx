import { useState } from 'react'
import { useDados } from '../../servicos/useDados.js'
import { nomesTipo, plural } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import BarraOcupacao from '../../componentes/BarraOcupacao.jsx'
import CampoBusca, { contemBusca } from '../../componentes/CampoBusca.jsx'
import Etiqueta from '../../componentes/Etiqueta.jsx'

function AlunosDaTurma({ turmaId }) {
  const { dados: alunos, erro, carregando } = useDados(`/professor/turmas/${turmaId}/alunos`)
  const [busca, setBusca] = useState('')

  if (carregando && !alunos) {
    return <p className="carregando">Carregando alunos…</p>
  }
  if (erro) {
    return <Aviso>{erro}</Aviso>
  }
  if (alunos.length === 0) {
    return <p className="nota">Nenhum aluno matriculado nesta turma até agora.</p>
  }

  const obrigatorias = alunos.filter((aluno) => aluno.tipo === 'OBRIGATORIA').length
  const visiveis = alunos.filter((aluno) => contemBusca(busca, aluno.nome, aluno.matricula, aluno.email))

  return (
    <>
      <div className="ferramentas-simples">
        <p className="nota">
          {plural(alunos.length, 'aluno', 'alunos')}: {obrigatorias} como obrigatória e {alunos.length - obrigatorias} como optativa.
        </p>
        <CampoBusca valor={busca} aoMudar={setBusca} placeholder="Buscar aluno por nome ou matrícula" />
      </div>
      {visiveis.length === 0 ? (
        <p className="nota">Nenhum aluno encontrado para "{busca}".</p>
      ) : (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Matrícula</th>
                <th>Nome</th>
                <th>E-mail</th>
                <th>Tipo</th>
              </tr>
            </thead>
            <tbody>
              {visiveis.map((aluno) => (
                <tr key={aluno.id}>
                  <td>{aluno.matricula}</td>
                  <td>{aluno.nome}</td>
                  <td>{aluno.email}</td>
                  <td>{nomesTipo[aluno.tipo]}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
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
          <p className="subtitulo">Veja quantos alunos cada turma tem e quem está matriculado.</p>
        </div>
      </div>
      <Aviso>{erro}</Aviso>
      {turmas?.length === 0 && <div className="caixa-vazia">Você ainda não foi escolhido para nenhuma turma em um currículo.</div>}
      <div className="lista-cartoes">
        {turmas?.map((turma) => (
          <article key={turma.id} className="cartao">
            <header className="cartao-cabecalho">
              <div>
                <h2>{turma.disciplina}</h2>
                <p className="subtitulo">
                  {turma.codigo}, semestre {turma.semestre}
                </p>
              </div>
              {turma.situacao !== 'ABERTA' && <Etiqueta situacao={turma.situacao} />}
            </header>
            <BarraOcupacao inscritos={turma.inscritos} />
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
