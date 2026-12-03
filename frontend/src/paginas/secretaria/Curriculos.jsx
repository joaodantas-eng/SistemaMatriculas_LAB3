import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../../servicos/api.js'
import { useDados } from '../../servicos/useDados.js'
import { formatarDataHora, formatarMoeda, plural } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'
import BarraOcupacao, { MINIMO_ALUNOS } from '../../componentes/BarraOcupacao.jsx'
import Confirmacao from '../../componentes/Confirmacao.jsx'
import Etiqueta from '../../componentes/Etiqueta.jsx'
import { useNotificacao } from '../../componentes/Notificacao.jsx'

function proximoSemestre() {
  const hoje = new Date()
  return hoje.getMonth() < 6 ? `${hoje.getFullYear()}/2` : `${hoje.getFullYear() + 1}/1`
}

function paraCampoDataHora(data) {
  const ajustada = new Date(data.getTime() - data.getTimezoneOffset() * 60000)
  return ajustada.toISOString().slice(0, 16)
}

function FormularioCurriculo({ aoGerar, aoCancelar }) {
  const { dados: cursos } = useDados('/secretaria/cursos')
  const { dados: professores } = useDados('/secretaria/professores')
  const [cursoId, setCursoId] = useState('')
  const { dados: disciplinas } = useDados(cursoId ? `/secretaria/disciplinas?cursoId=${cursoId}` : null)
  const [semestre, setSemestre] = useState(proximoSemestre)
  const [inicio, setInicio] = useState(() => paraCampoDataHora(new Date()))
  const [fim, setFim] = useState(() => paraCampoDataHora(new Date(Date.now() + 14 * 86400000)))
  const [ofertas, setOfertas] = useState({})
  const [valorUnico, setValorUnico] = useState('')
  const [erro, setErro] = useState('')
  const [salvando, setSalvando] = useState(false)

  function alterarOferta(disciplinaId, alteracao) {
    setOfertas({ ...ofertas, [disciplinaId]: { incluida: false, professorId: '', valor: '', ...ofertas[disciplinaId], ...alteracao } })
  }

  const todasMarcadas = disciplinas?.length > 0 && disciplinas.every((disciplina) => ofertas[disciplina.id]?.incluida)

  function marcarTodas(incluida) {
    const novas = { ...ofertas }
    for (const disciplina of disciplinas ?? []) {
      novas[disciplina.id] = { incluida: false, professorId: '', valor: '', ...novas[disciplina.id], incluida }
    }
    setOfertas(novas)
  }

  function aplicarValorUnico() {
    if (valorUnico === '') {
      return
    }
    const novas = { ...ofertas }
    for (const [disciplinaId, oferta] of Object.entries(novas)) {
      if (oferta.incluida) {
        novas[disciplinaId] = { ...oferta, valor: valorUnico }
      }
    }
    setOfertas(novas)
  }

  async function gerar(evento) {
    evento.preventDefault()
    const selecionadas = Object.entries(ofertas).filter(([, oferta]) => oferta.incluida)
    if (selecionadas.some(([, oferta]) => !oferta.professorId || oferta.valor === '')) {
      setErro('Escolha o professor e o valor de cada disciplina marcada.')
      return
    }
    setSalvando(true)
    setErro('')
    try {
      const curriculo = await api.criar('/secretaria/curriculos', {
        semestre,
        cursoId,
        inicioMatriculas: `${inicio}:00`,
        fimMatriculas: `${fim}:00`,
        ofertas: selecionadas.map(([disciplinaId, oferta]) => ({
          disciplinaId,
          professorId: oferta.professorId,
          valor: Number(oferta.valor),
        })),
      })
      aoGerar(curriculo)
    } catch (falha) {
      setErro(falha.message)
    } finally {
      setSalvando(false)
    }
  }

  return (
    <form className="cartao formulario" onSubmit={gerar}>
      <h2>Gerar currículo do semestre</h2>
      <div className="formulario-grade">
        <label>
          Semestre
          <input value={semestre} onChange={(evento) => setSemestre(evento.target.value)} placeholder="2027/1" required />
        </label>
        <label>
          Curso
          <select value={cursoId} onChange={(evento) => { setCursoId(evento.target.value); setOfertas({}) }} required>
            <option value="">Selecione…</option>
            {cursos?.map((curso) => <option key={curso.id} value={curso.id}>{curso.nome}</option>)}
          </select>
        </label>
        <label>
          Início das matrículas
          <input type="datetime-local" value={inicio} onChange={(evento) => setInicio(evento.target.value)} required />
        </label>
        <label>
          Fim das matrículas
          <input type="datetime-local" value={fim} onChange={(evento) => setFim(evento.target.value)} required />
        </label>
      </div>

      {cursoId && disciplinas?.length > 0 && (
        <div className="ferramentas-simples">
          <button type="button" className="botao botao-pequeno" onClick={() => marcarTodas(!todasMarcadas)}>
            {todasMarcadas ? 'Desmarcar todas' : 'Marcar todas'}
          </button>
          <label className="rotulo-linha">
            Mesmo valor para as marcadas (R$)
            <input
              type="number"
              min="0"
              step="0.01"
              className="campo-valor"
              value={valorUnico}
              onChange={(evento) => setValorUnico(evento.target.value)}
            />
          </label>
          <button type="button" className="botao botao-pequeno" onClick={aplicarValorUnico} disabled={valorUnico === ''}>
            Aplicar valor
          </button>
        </div>
      )}

      {cursoId && (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Oferecer</th>
                <th>Disciplina</th>
                <th>Professor</th>
                <th>Valor (R$)</th>
              </tr>
            </thead>
            <tbody>
              {disciplinas?.length === 0 && (
                <tr><td colSpan="4">Este curso ainda não tem disciplinas cadastradas.</td></tr>
              )}
              {disciplinas?.map((disciplina) => {
                const oferta = ofertas[disciplina.id] ?? {}
                return (
                  <tr key={disciplina.id}>
                    <td>
                      <input
                        type="checkbox"
                        aria-label={`Oferecer ${disciplina.nome}`}
                        checked={Boolean(oferta.incluida)}
                        onChange={(evento) => alterarOferta(disciplina.id, { incluida: evento.target.checked })}
                      />
                    </td>
                    <td>
                      <strong>{disciplina.nome}</strong>
                      <small className="codigo">{disciplina.codigo}, {disciplina.creditos} créditos</small>
                    </td>
                    <td>
                      <select
                        value={oferta.professorId ?? ''}
                        disabled={!oferta.incluida}
                        aria-label={`Professor de ${disciplina.nome}`}
                        onChange={(evento) => alterarOferta(disciplina.id, { professorId: evento.target.value })}
                      >
                        <option value="">Selecione…</option>
                        {professores?.map((professor) => <option key={professor.id} value={professor.id}>{professor.nome}</option>)}
                      </select>
                    </td>
                    <td>
                      <input
                        type="number"
                        min="0"
                        step="0.01"
                        className="campo-valor"
                        value={oferta.valor ?? ''}
                        disabled={!oferta.incluida}
                        aria-label={`Valor de ${disciplina.nome}`}
                        onChange={(evento) => alterarOferta(disciplina.id, { valor: evento.target.value })}
                      />
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      <Aviso>{erro}</Aviso>
      <div className="grupo-botoes">
        <button type="submit" className="botao botao-principal" disabled={salvando}>
          {salvando ? 'Gerando…' : 'Gerar currículo'}
        </button>
        <button type="button" className="botao" onClick={aoCancelar}>Cancelar</button>
      </div>
    </form>
  )
}

function DetalheCurriculo({ curriculoId, aoAlterar }) {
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
        `Período encerrado: ${plural(resultado.turmasAtivas, 'turma ativa', 'turmas ativas')}, ${plural(resultado.turmasCanceladas, 'cancelada', 'canceladas')} e ${plural(resultado.matriculasCanceladas, 'matrícula desfeita', 'matrículas desfeitas')}.`,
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

  return (
    <section className="cartao">
      <header className="cartao-cabecalho">
        <div>
          <h2>{curriculo.curso}, {curriculo.semestre}</h2>
          <p className="subtitulo">
            Matrículas de {formatarDataHora(curriculo.inicioMatriculas)} a {formatarDataHora(curriculo.fimMatriculas)}
          </p>
        </div>
        {curriculo.situacao === 'ABERTO' && (
          <button type="button" className="botao botao-perigo" onClick={() => setConfirmando(true)}>Encerrar período de matrículas</button>
        )}
      </header>
      <Aviso aoFechar={() => setFalha('')}>{falha}</Aviso>
      <Confirmacao
        aberta={confirmando}
        titulo={`Encerrar o período de matrículas de ${curriculo.semestre}?`}
        textoConfirmar="Encerrar período"
        perigo
        ocupado={ocupado}
        aoCancelar={() => setConfirmando(false)}
        aoConfirmar={encerrar}
      >
        <p>
          Os alunos não vão mais poder se matricular nem cancelar neste currículo. Turmas com menos de {MINIMO_ALUNOS} alunos serão canceladas e
          isso não pode ser desfeito.
        </p>
      </Confirmacao>
      <div className="tabela-rolagem">
        <table className="tabela">
          <thead>
            <tr>
              <th>Disciplina</th>
              <th>Professor</th>
              <th className="numero">Valor</th>
              <th>Ocupação</th>
              <th>Situação</th>
            </tr>
          </thead>
          <tbody>
            {curriculo.turmas.map((turma) => (
              <tr key={turma.id}>
                <td>
                  <strong>{turma.disciplina}</strong>
                  <small className="codigo">{turma.codigo}</small>
                </td>
                <td>{turma.professor}</td>
                <td className="numero">{formatarMoeda(turma.valor)}</td>
                <td><BarraOcupacao inscritos={turma.inscritos} /></td>
                <td><Etiqueta situacao={turma.situacao} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}

export default function Curriculos() {
  const { dados: curriculos, erro, carregando, recarregar } = useDados('/secretaria/curriculos')
  const [parametros] = useSearchParams()
  const [gerando, setGerando] = useState(parametros.get('gerar') === '1')
  const [selecionado, setSelecionado] = useState(null)

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Currículos</h1>
          <p className="subtitulo">Gere o currículo de cada semestre, acompanhe as inscrições e encerre o período de matrículas.</p>
        </div>
        {!gerando && (
          <button type="button" className="botao botao-principal" onClick={() => setGerando(true)}>Gerar currículo</button>
        )}
      </div>
      <Aviso>{erro}</Aviso>

      {gerando && (
        <FormularioCurriculo
          aoCancelar={() => setGerando(false)}
          aoGerar={(curriculo) => {
            setGerando(false)
            setSelecionado(curriculo.id)
            recarregar()
          }}
        />
      )}

      {carregando && !curriculos && <p className="carregando">Carregando…</p>}
      {curriculos?.length === 0 && !gerando && <p className="vazio">Nenhum currículo gerado ainda.</p>}
      <div className="lista-curriculos">
        {curriculos?.map((curriculo) => (
          <button
            type="button"
            key={curriculo.id}
            className={`item-curriculo ${selecionado === curriculo.id ? 'selecionado' : ''}`}
            onClick={() => setSelecionado(selecionado === curriculo.id ? null : curriculo.id)}
            aria-pressed={selecionado === curriculo.id}
          >
            <span className="item-curriculo-titulo">{curriculo.semestre}, {curriculo.curso}</span>
            <span className="nota">até {formatarDataHora(curriculo.fimMatriculas)}</span>
            <Etiqueta situacao={curriculo.situacao} />
          </button>
        ))}
      </div>

      {selecionado && <DetalheCurriculo key={selecionado} curriculoId={selecionado} aoAlterar={recarregar} />}
    </>
  )
}
