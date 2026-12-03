import { useDados } from '../../servicos/useDados.js'
import { formatarDataHora, formatarMoeda, nomesTipo } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import Etiqueta from '../../componentes/Etiqueta.jsx'

export default function HistoricoAluno() {
  const { dados: matriculas, erro, carregando } = useDados('/aluno/matriculas')

  if (carregando && !matriculas) {
    return <p className="carregando">Carregando…</p>
  }

  return (
    <>
      <div className="cabecalho-pagina">
        <h1>Histórico de matrículas</h1>
      </div>
      <Aviso>{erro}</Aviso>
      {matriculas?.length === 0 && <p className="vazio">Você ainda não fez nenhuma matrícula.</p>}
      {matriculas?.length > 0 && (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Semestre</th>
                <th>Disciplina</th>
                <th>Tipo</th>
                <th className="numero">Valor</th>
                <th>Feita em</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {matriculas.map((matricula) => (
                <tr key={matricula.id}>
                  <td>{matricula.semestre}</td>
                  <td>
                    <strong>{matricula.turma?.disciplina}</strong>
                    <small className="codigo">{matricula.turma?.professor}</small>
                  </td>
                  <td>{nomesTipo[matricula.tipo]}</td>
                  <td className="numero">{formatarMoeda(matricula.turma?.valor)}</td>
                  <td>{formatarDataHora(matricula.realizadaEm)}</td>
                  <td>
                    <Etiqueta situacao={matricula.situacao} texto={matricula.situacao === 'ATIVA' ? 'Matriculado' : undefined} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
