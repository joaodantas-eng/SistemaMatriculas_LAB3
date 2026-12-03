import { useState } from 'react'
import { api } from '../../servicos/api.js'
import { useDados } from '../../servicos/useDados.js'
import { formatarDataHora, formatarMoeda, nomesTipo } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import Etiqueta from '../../componentes/Etiqueta.jsx'

export default function PainelAluno() {
  const { dados: painel, erro, carregando, recarregar } = useDados('/aluno/painel')
  const [mensagem, setMensagem] = useState({ tipo: 'sucesso', texto: '' })
  const [ocupado, setOcupado] = useState('')

  async function executar(chave, acao, sucesso) {
    setOcupado(chave)
    try {
      await acao()
      setMensagem({ tipo: 'sucesso', texto: sucesso })
    } catch (falha) {
      setMensagem({ tipo: 'erro', texto: falha.message })
    } finally {
      setOcupado('')
      recarregar()
    }
  }

  if (carregando && !painel) {
    return <p className="carregando">Carregando…</p>
  }
  if (erro) {
    return <Aviso>{erro}</Aviso>
  }

  const curriculo = painel.curriculo
  if (!curriculo) {
    return (
      <section className="vazio">
        <h1>Matrícula</h1>
        <p>A secretaria ainda não gerou o currículo do próximo semestre para o seu curso.</p>
      </section>
    )
  }

  const matriculaPorTurma = new Map(painel.matriculasDoSemestre.map((matricula) => [matricula.turma.id, matricula]))
  const restantes = {
    OBRIGATORIA: painel.limiteObrigatorias - painel.obrigatoriasUsadas,
    OPTATIVA: painel.limiteOptativas - painel.optativasUsadas,
  }
  const totalSemestre = painel.matriculasDoSemestre.reduce((soma, matricula) => soma + Number(matricula.turma.valor), 0)

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Matrícula {curriculo.semestre}</h1>
          <p className="subtitulo">
            {curriculo.curso} · período de {formatarDataHora(curriculo.inicioMatriculas)} a {formatarDataHora(curriculo.fimMatriculas)}
          </p>
        </div>
        <Etiqueta
          situacao={curriculo.emPeriodoDeMatricula ? 'ABERTO' : 'ENCERRADO'}
          texto={curriculo.emPeriodoDeMatricula ? 'Período de matrículas aberto' : 'Fora do período de matrículas'}
        />
      </div>

      <div className="resumo">
        <div className="resumo-item">
          <span className="resumo-numero">{painel.obrigatoriasUsadas}/{painel.limiteObrigatorias}</span>
          <span>Obrigatórias (1ª opção)</span>
        </div>
        <div className="resumo-item">
          <span className="resumo-numero">{painel.optativasUsadas}/{painel.limiteOptativas}</span>
          <span>Optativas (alternativas)</span>
        </div>
        <div className="resumo-item">
          <span className="resumo-numero">{formatarMoeda(totalSemestre)}</span>
          <span>Enviado ao sistema de cobranças</span>
        </div>
      </div>

      <Aviso tipo={mensagem.tipo} aoFechar={() => setMensagem({ ...mensagem, texto: '' })}>{mensagem.texto}</Aviso>

      <div className="tabela-rolagem">
        <table className="tabela">
          <thead>
            <tr>
              <th>Disciplina</th>
              <th>Professor</th>
              <th className="numero">Créditos</th>
              <th className="numero">Valor</th>
              <th className="numero">Vagas</th>
              <th>Situação</th>
              <th className="acoes">Sua matrícula</th>
            </tr>
          </thead>
          <tbody>
            {curriculo.turmas.map((turma) => {
              const matricula = matriculaPorTurma.get(turma.id)
              const podeMatricular = curriculo.emPeriodoDeMatricula && turma.situacao === 'ABERTA' && !matricula
              return (
                <tr key={turma.id}>
                  <td>
                    <strong>{turma.disciplina}</strong>
                    <small className="codigo">{turma.codigo}</small>
                  </td>
                  <td>{turma.professor}</td>
                  <td className="numero">{turma.creditos}</td>
                  <td className="numero">{formatarMoeda(turma.valor)}</td>
                  <td className="numero">{turma.vagas}</td>
                  <td><Etiqueta situacao={turma.situacao} /></td>
                  <td className="acoes">
                    {matricula ? (
                      <div className="grupo-botoes">
                        <span className="matriculado">{nomesTipo[matricula.tipo]}</span>
                        <button
                          type="button"
                          className="botao botao-perigo"
                          disabled={!curriculo.emPeriodoDeMatricula || ocupado !== ''}
                          onClick={() => executar(matricula.id, () => api.excluir(`/aluno/matriculas/${matricula.id}`), `Matrícula em ${turma.disciplina} cancelada.`)}
                        >
                          Cancelar
                        </button>
                      </div>
                    ) : (
                      <div className="grupo-botoes">
                        {['OBRIGATORIA', 'OPTATIVA'].map((tipo) => (
                          <button
                            key={tipo}
                            type="button"
                            className={tipo === 'OBRIGATORIA' ? 'botao botao-principal' : 'botao'}
                            disabled={!podeMatricular || restantes[tipo] <= 0 || ocupado !== ''}
                            title={restantes[tipo] <= 0 ? `Limite de ${nomesTipo[tipo].toLowerCase()}s atingido` : undefined}
                            onClick={() => executar(turma.id + tipo, () => api.criar('/aluno/matriculas', { turmaId: turma.id, tipo }), `Matrícula em ${turma.disciplina} realizada.`)}
                          >
                            {nomesTipo[tipo]}
                          </button>
                        ))}
                      </div>
                    )}
                  </td>
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
      <p className="nota">
        Cada disciplina tem no máximo 60 alunos. No fim do período, só passa a ocorrer no semestre seguinte a disciplina com pelo menos 3 matriculados.
      </p>
    </>
  )
}
