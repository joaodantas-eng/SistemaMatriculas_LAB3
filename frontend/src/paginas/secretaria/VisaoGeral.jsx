import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../../servicos/api.js'
import { useDados } from '../../servicos/useDados.js'
import { formatarPrazo, plural } from '../../servicos/formatos.js'
import Abas from '../../componentes/Abas.jsx'
import Aviso from '../../componentes/Aviso.jsx'
import BarraOcupacao, { MAXIMO_ALUNOS, MINIMO_ALUNOS, situacaoOcupacao } from '../../componentes/BarraOcupacao.jsx'
import Confirmacao from '../../componentes/Confirmacao.jsx'
import { useNotificacao } from '../../componentes/Notificacao.jsx'

function listarNomes(nomes) {
  if (nomes.length <= 1) {
    return nomes.join('')
  }
  return `${nomes.slice(0, -1).join(', ')} e ${nomes[nomes.length - 1]}`
}

function Resumo({ curriculo }) {
  const agora = new Date()
  const inicio = new Date(curriculo.inicioMatriculas)
  const turmas = curriculo.turmas
  const totalMatriculas = turmas.reduce((soma, turma) => soma + turma.inscritos, 0)
  const abaixo = turmas.filter((turma) => turma.inscritos < MINIMO_ALUNOS && turma.situacao !== 'CANCELADA')
  const quase = turmas.filter((turma) => situacaoOcupacao(turma.inscritos).classe === 'quase')

  let periodo
  if (curriculo.situacao === 'ENCERRADO') {
    periodo = <>O período de matrículas foi encerrado. </>
  } else if (agora < inicio) {
    periodo = (
      <>
        As matrículas abrem em <strong>{formatarPrazo(curriculo.inicioMatriculas)}</strong> e fecham em{' '}
        <strong>{formatarPrazo(curriculo.fimMatriculas)}</strong>.{' '}
      </>
    )
  } else {
    periodo = (
      <>
        As matrículas fecham em <strong>{formatarPrazo(curriculo.fimMatriculas)}</strong>.{' '}
      </>
    )
  }

  return (
    <p className="resumo-texto">
      {periodo}
      Há <strong>{plural(totalMatriculas, 'matrícula', 'matrículas')}</strong> em {plural(turmas.length, 'turma', 'turmas')}.{' '}
      {curriculo.situacao === 'ABERTO' &&
        (abaixo.length > 0 ? (
          <>
            Se o período fechasse agora, <span className="destaque">{listarNomes(abaixo.map((turma) => turma.disciplina))}</span>{' '}
            {abaixo.length === 1 ? 'seria cancelada' : 'seriam canceladas'} por ter menos de {MINIMO_ALUNOS} alunos.{' '}
          </>
        ) : (
          <>Todas as turmas já têm o mínimo de {MINIMO_ALUNOS} alunos. </>
        ))}
      {quase.length > 0 && (
        <>
          {listarNomes(quase.map((turma) => `${turma.disciplina} (${turma.inscritos} de ${MAXIMO_ALUNOS})`))}{' '}
          {quase.length === 1 ? 'está quase lotada.' : 'estão quase lotadas.'}
        </>
      )}
    </p>
  )
}

function Etapas({ curriculo }) {
  const agora = new Date()
  const professores = new Set(curriculo.turmas.map((turma) => turma.professorId)).size
  const abriu = agora >= new Date(curriculo.inicioMatriculas)
  const encerrado = curriculo.situacao === 'ENCERRADO'
  const etapas = [
    {
      titulo: 'Currículo gerado',
      detalhe: `${plural(curriculo.turmas.length, 'disciplina', 'disciplinas')} e ${plural(professores, 'professor', 'professores')}`,
      feita: true,
    },
    { titulo: abriu ? 'Matrículas abertas' : 'Abertura das matrículas', detalhe: formatarPrazo(curriculo.inicioMatriculas), feita: abriu },
    {
      titulo: 'Encerramento do período',
      detalhe: `${formatarPrazo(curriculo.fimMatriculas)}. Turmas com menos de ${MINIMO_ALUNOS} alunos são canceladas.`,
      feita: encerrado,
    },
    { titulo: 'Início das aulas', detalhe: `Semestre ${curriculo.semestre}`, feita: false },
  ]
  return (
    <ul className="etapas">
      {etapas.map((etapa) => (
        <li key={etapa.titulo} className={etapa.feita ? '' : 'futura'}>
          <strong>{etapa.titulo}</strong>
          <small>{etapa.detalhe}</small>
        </li>
      ))}
    </ul>
  )
}

function PainelCurriculo({ curriculoId, aoAlterar }) {
  const { dados: curriculo, erro, carregando, recarregar } = useDados(`/secretaria/curriculos/${curriculoId}`)
  const { notificar } = useNotificacao()
  const [confirmando, setConfirmando] = useState(false)
  const [ocupado, setOcupado] = useState(false)
  const [falha, setFalha] = useState('')

  async function encerrar() {
    setOcupado(true)
    try {
      const resultado = await api.criar(`/secretaria/curriculos/${curriculoId}/encerramento`)
      notificar(
        `Período encerrado: ${plural(resultado.turmasAtivas, 'turma ativa', 'turmas ativas')} e ${plural(resultado.turmasCanceladas, 'cancelada', 'canceladas')}.`,
      )
      setFalha('')
      recarregar()
      aoAlterar()
    } catch (problema) {
      setFalha(problema.message)
    } finally {
      setOcupado(false)
      setConfirmando(false)
    }
  }

  if (carregando && !curriculo) {
    return <p className="carregando">Carregando…</p>
  }
  if (erro) {
    return <Aviso>{erro}</Aviso>
  }

  const abaixo = curriculo.turmas.filter((turma) => turma.inscritos < MINIMO_ALUNOS)

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Semestre {curriculo.semestre}</h1>
          <p className="subtitulo">Currículo de {curriculo.curso}</p>
        </div>
        <div className="grupo-botoes">
          <Link to="/secretaria/curriculos?gerar=1" className="botao">
            Gerar currículo
          </Link>
          {curriculo.situacao === 'ABERTO' && (
            <button type="button" className="botao botao-principal" onClick={() => setConfirmando(true)}>
              Encerrar período de matrículas
            </button>
          )}
        </div>
      </div>
      <Aviso aoFechar={() => setFalha('')}>{falha}</Aviso>
      <Resumo curriculo={curriculo} />
      <div className="duas-colunas">
        <section className="cartao">
          <h2>Ocupação das turmas</h2>
          <ul className="lista-ocupacao">
            {curriculo.turmas.map((turma) => {
              const { classe, aviso } = situacaoOcupacao(turma.inscritos)
              return (
                <li key={turma.id}>
                  <span>
                    <strong>{turma.disciplina}</strong>
                    {aviso && <span className={`ocupacao-aviso ${classe}`}>{aviso}</span>}
                  </span>
                  <BarraOcupacao inscritos={turma.inscritos} comTexto={false} comAviso={false} />
                  <span className="numero">
                    {turma.inscritos} de {MAXIMO_ALUNOS}
                  </span>
                </li>
              )
            })}
          </ul>
        </section>
        <section className="cartao">
          <h2>Etapas do semestre</h2>
          <Etapas curriculo={curriculo} />
        </section>
      </div>
      <Confirmacao
        aberta={confirmando}
        titulo={`Encerrar o período de matrículas de ${curriculo.semestre}?`}
        textoConfirmar="Encerrar período"
        perigo
        ocupado={ocupado}
        aoCancelar={() => setConfirmando(false)}
        aoConfirmar={encerrar}
      >
        <p>Os alunos não vão mais poder se matricular nem cancelar matrículas neste currículo. Isso não pode ser desfeito.</p>
        {abaixo.length > 0 ? (
          <p>
            {listarNomes(abaixo.map((turma) => turma.disciplina))} {abaixo.length === 1 ? 'tem' : 'têm'} menos de {MINIMO_ALUNOS} alunos e{' '}
            {abaixo.length === 1 ? 'será cancelada' : 'serão canceladas'}. As matrículas nelas saem das cobranças dos alunos.
          </p>
        ) : (
          <p>Todas as turmas têm o mínimo de alunos e passam a ficar ativas.</p>
        )}
      </Confirmacao>
    </>
  )
}

export default function VisaoGeral() {
  const { dados: curriculos, erro, carregando, recarregar } = useDados('/secretaria/curriculos')
  const [escolhido, setEscolhido] = useState(null)

  if (carregando && !curriculos) {
    return <p className="carregando">Carregando…</p>
  }
  if (erro) {
    return <Aviso>{erro}</Aviso>
  }
  if (curriculos.length === 0) {
    return (
      <>
        <div className="cabecalho-pagina">
          <h1>Visão geral</h1>
        </div>
        <div className="caixa-vazia">
          <p>Nenhum currículo foi gerado ainda. Comece cadastrando cursos, disciplinas e professores e depois gere o currículo do semestre.</p>
          <Link to="/secretaria/curriculos?gerar=1" className="botao botao-principal">
            Gerar currículo
          </Link>
        </div>
      </>
    )
  }

  const abertos = curriculos.filter((curriculo) => curriculo.situacao === 'ABERTO')
  const opcoes = abertos.length > 0 ? abertos : curriculos.slice(0, 1)
  const atual = opcoes.find((curriculo) => curriculo.id === escolhido) ?? opcoes[0]

  return (
    <>
      {opcoes.length > 1 && (
        <div className="ferramentas">
          <Abas
            rotulo="Escolher currículo"
            valor={atual.id}
            aoMudar={setEscolhido}
            opcoes={opcoes.map((curriculo) => ({ valor: curriculo.id, texto: `${curriculo.curso}, ${curriculo.semestre}` }))}
          />
        </div>
      )}
      <PainelCurriculo key={atual.id} curriculoId={atual.id} aoAlterar={recarregar} />
    </>
  )
}
