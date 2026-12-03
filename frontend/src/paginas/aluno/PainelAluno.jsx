import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../servicos/api.js'
import { useDados } from '../../servicos/useDados.js'
import { formatarMoeda, formatarPrazo, nomesTipo, plural } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import Abas from '../../componentes/Abas.jsx'
import BarraOcupacao, { MAXIMO_ALUNOS, MINIMO_ALUNOS } from '../../componentes/BarraOcupacao.jsx'
import CampoBusca, { contemBusca } from '../../componentes/CampoBusca.jsx'
import Confirmacao from '../../componentes/Confirmacao.jsx'
import Gaveta from '../../componentes/Gaveta.jsx'
import MenuSuspenso from '../../componentes/MenuSuspenso.jsx'
import { useNotificacao } from '../../componentes/Notificacao.jsx'

const TIPOS = ['OBRIGATORIA', 'OPTATIVA']

function Vaga({ matricula }) {
  if (!matricula) {
    return <div className="vaga vaga-livre">Vaga livre</div>
  }
  const turma = matricula.turma
  return (
    <div className={`vaga vaga-ocupada ${matricula.tipo === 'OPTATIVA' ? 'vaga-optativa' : ''}`}>
      <span>{turma.disciplina}</span>
      <small>{turma.codigo}, {plural(turma.creditos, 'crédito', 'créditos')}</small>
    </div>
  )
}

function GradeSemestre({ painel }) {
  const porTipo = (tipo) => painel.matriculasDoSemestre.filter((matricula) => matricula.tipo === tipo)
  const obrigatorias = porTipo('OBRIGATORIA')
  const optativas = porTipo('OPTATIVA')
  const faltamObrigatorias = painel.limiteObrigatorias - obrigatorias.length
  const faltamOptativas = painel.limiteOptativas - optativas.length
  const total = painel.matriculasDoSemestre.reduce((soma, matricula) => soma + Number(matricula.turma.valor), 0)
  const creditos = painel.matriculasDoSemestre.reduce((soma, matricula) => soma + matricula.turma.creditos, 0)

  const pendencias = []
  if (faltamObrigatorias > 0) {
    pendencias.push(plural(faltamObrigatorias, 'obrigatória', 'obrigatórias'))
  }
  if (faltamOptativas > 0) {
    pendencias.push(plural(faltamOptativas, 'optativa', 'optativas'))
  }

  return (
    <section className="grade" aria-labelledby="titulo-grade">
      <div className="grade-cabecalho">
        <h2 id="titulo-grade">Sua grade do semestre</h2>
        <p>{pendencias.length ? `Falta escolher ${pendencias.join(' e ')}.` : 'Sua grade está completa.'}</p>
      </div>
      <div className="grade-colunas">
        <div className="grade-coluna">
          <h3>
            <strong>Obrigatórias</strong>, {obrigatorias.length} de {painel.limiteObrigatorias}
          </h3>
          <div className="vagas vagas-4">
            {Array.from({ length: painel.limiteObrigatorias }, (_, indice) => (
              <Vaga key={indice} matricula={obrigatorias[indice]} />
            ))}
          </div>
        </div>
        <div className="grade-coluna">
          <h3>
            <strong>Optativas</strong>, {optativas.length} de {painel.limiteOptativas}. Entram se uma obrigatória for cancelada
          </h3>
          <div className="vagas vagas-2">
            {Array.from({ length: painel.limiteOptativas }, (_, indice) => (
              <Vaga key={indice} matricula={optativas[indice]} />
            ))}
          </div>
        </div>
      </div>
      <div className="grade-rodape">
        <span>
          Total do semestre <strong>{formatarMoeda(total)}</strong>
        </span>
        <span>
          Créditos <strong>{creditos}</strong>
        </span>
        <Link to="/aluno/cobrancas">Ver cobranças</Link>
      </div>
    </section>
  )
}

export default function PainelAluno() {
  const { dados: painel, erro, carregando, recarregar } = useDados('/aluno/painel')
  const { notificar } = useNotificacao()
  const [falha, setFalha] = useState('')
  const [ocupado, setOcupado] = useState(false)
  const [filtro, setFiltro] = useState('todas')
  const [busca, setBusca] = useState('')
  const [detalheId, setDetalheId] = useState(null)
  const [cancelando, setCancelando] = useState(null)

  if (carregando && !painel) {
    return <p className="carregando">Carregando…</p>
  }
  if (erro && !painel) {
    return <Aviso>{erro}</Aviso>
  }

  const curriculo = painel.curriculo
  if (!curriculo) {
    return (
      <section className="vazio">
        <h1>Matrícula</h1>
        <p>A secretaria ainda não gerou o currículo do próximo semestre para o seu curso. Quando ela gerar, as disciplinas aparecem aqui.</p>
      </section>
    )
  }

  const matriculaPorTurma = new Map(painel.matriculasDoSemestre.map((matricula) => [matricula.turma.id, matricula]))
  const usadas = { OBRIGATORIA: painel.obrigatoriasUsadas, OPTATIVA: painel.optativasUsadas }
  const limites = { OBRIGATORIA: painel.limiteObrigatorias, OPTATIVA: painel.limiteOptativas }
  const restantes = { OBRIGATORIA: limites.OBRIGATORIA - usadas.OBRIGATORIA, OPTATIVA: limites.OPTATIVA - usadas.OPTATIVA }
  const totalSemestre = painel.matriculasDoSemestre.reduce((soma, matricula) => soma + Number(matricula.turma.valor), 0)
  const aberto = curriculo.emPeriodoDeMatricula

  function motivoBloqueio(turma) {
    if (!aberto) {
      return 'Fora do período de matrículas'
    }
    if (turma.situacao === 'LOTADA') {
      return 'Turma lotada'
    }
    if (turma.situacao !== 'ABERTA') {
      return 'Turma fechada para inscrições'
    }
    if (restantes.OBRIGATORIA <= 0 && restantes.OPTATIVA <= 0) {
      return 'Suas 6 vagas já estão ocupadas'
    }
    return ''
  }

  const disponivel = (turma) => !matriculaPorTurma.has(turma.id) && !motivoBloqueio(turma)
  const contagem = {
    todas: curriculo.turmas.length,
    disponiveis: curriculo.turmas.filter(disponivel).length,
    minhas: matriculaPorTurma.size,
  }
  const turmasVisiveis = curriculo.turmas
    .filter((turma) => {
      if (filtro === 'disponiveis') {
        return disponivel(turma)
      }
      if (filtro === 'minhas') {
        return matriculaPorTurma.has(turma.id)
      }
      return true
    })
    .filter((turma) => contemBusca(busca, turma.disciplina, turma.codigo, turma.professor))

  async function executar(acao) {
    setOcupado(true)
    setFalha('')
    try {
      await acao()
      return true
    } catch (problema) {
      setFalha(problema.message)
      return false
    } finally {
      setOcupado(false)
      recarregar()
    }
  }

  async function matricular(turma, tipo) {
    const deuCerto = await executar(() => api.criar('/aluno/matriculas', { turmaId: turma.id, tipo }))
    if (deuCerto) {
      setDetalheId(null)
      notificar(`Matrícula em ${turma.disciplina} feita como ${nomesTipo[tipo].toLowerCase()}.`)
    }
  }

  async function confirmarCancelamento() {
    const { matricula, turma } = cancelando
    const deuCerto = await executar(() => api.excluir(`/aluno/matriculas/${matricula.id}`))
    setCancelando(null)
    if (deuCerto) {
      notificar(`Matrícula em ${turma.disciplina} cancelada.`, {
        rotulo: 'Desfazer',
        executar: () => matricular(turma, matricula.tipo),
      })
    }
  }

  function opcoesMatricula(turma) {
    return TIPOS.map((tipo) => ({
      titulo: `Como ${nomesTipo[tipo].toLowerCase()}`,
      descricao:
        restantes[tipo] > 0
          ? `Você tem ${plural(restantes[tipo], `vaga ${nomesTipo[tipo].toLowerCase()} livre`, `vagas ${nomesTipo[tipo].toLowerCase()}s livres`)}`
          : `Suas ${limites[tipo]} vagas ${nomesTipo[tipo].toLowerCase()}s estão ocupadas`,
      desabilitada: restantes[tipo] <= 0,
      executar: () => matricular(turma, tipo),
    }))
  }

  const detalhe = curriculo.turmas.find((turma) => turma.id === detalheId)
  const detalheMatricula = detalhe && matriculaPorTurma.get(detalhe.id)
  const detalheBloqueio = detalhe && motivoBloqueio(detalhe)

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Matrícula {curriculo.semestre}</h1>
          <p className="subtitulo">
            {curriculo.curso}.{' '}
            {aberto ? (
              <>Matrículas abertas até <strong>{formatarPrazo(curriculo.fimMatriculas)}</strong>.</>
            ) : (
              <>O período de matrículas vai de {formatarPrazo(curriculo.inicioMatriculas)} a {formatarPrazo(curriculo.fimMatriculas)}.</>
            )}
          </p>
        </div>
      </div>

      <GradeSemestre painel={painel} />

      <Aviso aoFechar={() => setFalha('')}>{falha}</Aviso>

      <div className="ferramentas">
        <Abas
          rotulo="Filtrar disciplinas"
          valor={filtro}
          aoMudar={setFiltro}
          opcoes={[
            { valor: 'todas', texto: 'Todas', total: contagem.todas },
            { valor: 'disponiveis', texto: 'Com vagas', total: contagem.disponiveis },
            { valor: 'minhas', texto: 'Minhas', total: contagem.minhas },
          ]}
        />
        <CampoBusca valor={busca} aoMudar={setBusca} placeholder="Buscar disciplina" />
      </div>

      {turmasVisiveis.length === 0 ? (
        <div className="caixa-vazia">
          {busca ? `Nenhuma disciplina encontrada para "${busca}".` : 'Nenhuma disciplina neste filtro.'}
        </div>
      ) : (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Professor</th>
                <th className="numero">Valor</th>
                <th>Ocupação</th>
                <th className="acoes">Sua matrícula</th>
              </tr>
            </thead>
            <tbody>
              {turmasVisiveis.map((turma) => {
                const matricula = matriculaPorTurma.get(turma.id)
                const bloqueio = motivoBloqueio(turma)
                return (
                  <tr key={turma.id} className={matricula ? 'minha' : ''}>
                    <td>
                      <button type="button" className="link-disciplina" onClick={() => setDetalheId(turma.id)}>
                        {turma.disciplina}
                      </button>
                      <span className="codigo">
                        {turma.codigo}, {plural(turma.creditos, 'crédito', 'créditos')}
                      </span>
                    </td>
                    <td>{turma.professor}</td>
                    <td className="numero">{formatarMoeda(turma.valor)}</td>
                    <td>
                      <BarraOcupacao inscritos={turma.inscritos} />
                    </td>
                    <td className="acoes">
                      {matricula ? (
                        <div className="grupo-botoes">
                          <span className="matriculado">{nomesTipo[matricula.tipo]}</span>
                          <button
                            type="button"
                            className="botao botao-pequeno botao-perigo"
                            disabled={!aberto || ocupado}
                            onClick={() => setCancelando({ matricula, turma })}
                          >
                            Cancelar
                          </button>
                        </div>
                      ) : (
                        <>
                          <MenuSuspenso rotulo="Matricular" desabilitado={Boolean(bloqueio) || ocupado} opcoes={opcoesMatricula(turma)} />
                          {bloqueio && <span className="motivo">{bloqueio}</span>}
                        </>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
      <p className="nota">
        Cada turma aceita até {MAXIMO_ALUNOS} alunos. Ao fim do período, turmas com menos de {MINIMO_ALUNOS} matriculados são canceladas e saem da sua cobrança.
      </p>

      <Gaveta
        aberta={Boolean(detalhe)}
        sobretitulo={detalhe && `${detalhe.codigo}, ${plural(detalhe.creditos, 'crédito', 'créditos')}`}
        titulo={detalhe?.disciplina}
        aoFechar={() => setDetalheId(null)}
        rodape={
          detalhe &&
          (detalheMatricula ? (
            <button
              type="button"
              className="botao botao-perigo"
              disabled={!aberto || ocupado}
              onClick={() => {
                setDetalheId(null)
                setCancelando({ matricula: detalheMatricula, turma: detalhe })
              }}
            >
              Cancelar matrícula
            </button>
          ) : (
            <>
              <button
                type="button"
                className="botao"
                disabled={Boolean(detalheBloqueio) || restantes.OPTATIVA <= 0 || ocupado}
                onClick={() => matricular(detalhe, 'OPTATIVA')}
              >
                Matricular como optativa
              </button>
              <button
                type="button"
                className="botao botao-principal"
                disabled={Boolean(detalheBloqueio) || restantes.OBRIGATORIA <= 0 || ocupado}
                onClick={() => matricular(detalhe, 'OBRIGATORIA')}
              >
                Matricular como obrigatória
              </button>
            </>
          ))
        }
      >
        {detalhe && (
          <>
            <dl className="dados">
              <dt>Professor</dt>
              <dd>{detalhe.professor}</dd>
              <dt>Valor</dt>
              <dd>{formatarMoeda(detalhe.valor)} no semestre</dd>
              <dt>Vagas</dt>
              <dd>
                {detalhe.vagas} de {MAXIMO_ALUNOS} livres
              </dd>
              {detalheMatricula && (
                <>
                  <dt>Sua matrícula</dt>
                  <dd>{nomesTipo[detalheMatricula.tipo]}</dd>
                </>
              )}
            </dl>
            <BarraOcupacao inscritos={detalhe.inscritos} />
            {detalhe.inscritos < MINIMO_ALUNOS && (
              <Aviso tipo="atencao">
                A turma só acontece com pelo menos {MINIMO_ALUNOS} alunos. Se não chegar a isso até {formatarPrazo(curriculo.fimMatriculas)}, ela é
                cancelada e o valor sai da cobrança de quem se matriculou.
              </Aviso>
            )}
            {detalheBloqueio && !detalheMatricula && <Aviso tipo="atencao">{detalheBloqueio}.</Aviso>}
          </>
        )}
      </Gaveta>

      <Confirmacao
        aberta={Boolean(cancelando)}
        titulo={cancelando && `Cancelar a matrícula em ${cancelando.turma.disciplina}?`}
        textoConfirmar="Cancelar matrícula"
        perigo
        ocupado={ocupado}
        aoCancelar={() => setCancelando(null)}
        aoConfirmar={confirmarCancelamento}
      >
        {cancelando && (
          <>
            <p>
              A vaga volta para a turma e você pode se matricular de novo até {formatarPrazo(curriculo.fimMatriculas)}, se ainda houver vaga.
            </p>
            <ul>
              <li>
                Suas {nomesTipo[cancelando.matricula.tipo].toLowerCase()}s passam de {usadas[cancelando.matricula.tipo]} para{' '}
                {usadas[cancelando.matricula.tipo] - 1}
              </li>
              <li>
                O total do semestre cai de {formatarMoeda(totalSemestre)} para {formatarMoeda(totalSemestre - Number(cancelando.turma.valor))}
              </li>
            </ul>
          </>
        )}
      </Confirmacao>
    </>
  )
}
