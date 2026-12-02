import { useState } from 'react'
import { api } from '../servicos/api.js'
import { useDados } from '../servicos/useDados.js'
import Aviso from './Aviso.jsx'

function Campo({ campo, valor, aoMudar, editando }) {
  const obrigatorio = campo.obrigatorio && !(editando && campo.tipo === 'password')
  if (campo.tipo === 'select') {
    return (
      <label>
        {campo.rotulo}
        <select value={valor} onChange={(evento) => aoMudar(evento.target.value)} required={obrigatorio}>
          <option value="">Selecione…</option>
          {campo.opcoes.map((opcao) => (
            <option key={opcao.valor} value={opcao.valor}>{opcao.texto}</option>
          ))}
        </select>
      </label>
    )
  }
  return (
    <label>
      {campo.rotulo}
      {editando && campo.tipo === 'password' && <small> (deixe em branco para manter)</small>}
      <input
        type={campo.tipo ?? 'text'}
        value={valor}
        min={campo.tipo === 'number' ? 1 : undefined}
        onChange={(evento) => aoMudar(evento.target.value)}
        required={obrigatorio}
        autoComplete={campo.tipo === 'password' ? 'new-password' : 'off'}
      />
    </label>
  )
}

export default function CadastroGenerico({ titulo, descricao, caminho, campos, colunas, nomeItem, aoAlterar }) {
  const { dados: itens, erro, carregando, recarregar } = useDados(caminho)
  const [formulario, setFormulario] = useState(null)
  const [editandoId, setEditandoId] = useState(null)
  const [mensagem, setMensagem] = useState({ tipo: 'sucesso', texto: '' })
  const [salvando, setSalvando] = useState(false)

  function abrirNovo() {
    setEditandoId(null)
    setFormulario(Object.fromEntries(campos.map((campo) => [campo.nome, ''])))
  }

  function abrirEdicao(item) {
    setEditandoId(item.id)
    setFormulario(Object.fromEntries(campos.map((campo) => [campo.nome, campo.tipo === 'password' ? '' : item[campo.nome] ?? ''])))
  }

  async function salvar(evento) {
    evento.preventDefault()
    setSalvando(true)
    const corpo = Object.fromEntries(
      campos.map((campo) => [campo.nome, campo.tipo === 'number' ? Number(formulario[campo.nome]) : formulario[campo.nome] || null]),
    )
    try {
      if (editandoId) {
        await api.atualizar(`${caminho}/${editandoId}`, corpo)
      } else {
        await api.criar(caminho, corpo)
      }
      setMensagem({ tipo: 'sucesso', texto: `${nomeItem} ${editandoId ? 'atualizado' : 'cadastrado'} com sucesso.` })
      setFormulario(null)
      recarregar()
      aoAlterar?.()
    } catch (falha) {
      setMensagem({ tipo: 'erro', texto: falha.message })
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(item) {
    if (!window.confirm(`Excluir "${item.nome}"? Essa ação não pode ser desfeita.`)) {
      return
    }
    try {
      await api.excluir(`${caminho}/${item.id}`)
      setMensagem({ tipo: 'sucesso', texto: `${nomeItem} excluído.` })
      recarregar()
      aoAlterar?.()
    } catch (falha) {
      setMensagem({ tipo: 'erro', texto: falha.message })
    }
  }

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>{titulo}</h1>
          {descricao && <p className="subtitulo">{descricao}</p>}
        </div>
        {!formulario && (
          <button type="button" className="botao botao-principal" onClick={abrirNovo}>
            Novo {nomeItem.toLowerCase()}
          </button>
        )}
      </div>

      <Aviso tipo={mensagem.tipo} aoFechar={() => setMensagem({ ...mensagem, texto: '' })}>{mensagem.texto}</Aviso>
      <Aviso>{erro}</Aviso>

      {formulario && (
        <form className="cartao formulario formulario-grade" onSubmit={salvar}>
          <h2>{editandoId ? `Editar ${nomeItem.toLowerCase()}` : `Novo ${nomeItem.toLowerCase()}`}</h2>
          {campos.map((campo) => (
            <Campo
              key={campo.nome}
              campo={campo}
              valor={formulario[campo.nome]}
              editando={Boolean(editandoId)}
              aoMudar={(valor) => setFormulario({ ...formulario, [campo.nome]: valor })}
            />
          ))}
          <div className="grupo-botoes formulario-rodape">
            <button type="submit" className="botao botao-principal" disabled={salvando}>
              {salvando ? 'Salvando…' : 'Salvar'}
            </button>
            <button type="button" className="botao" onClick={() => setFormulario(null)}>
              Cancelar
            </button>
          </div>
        </form>
      )}

      {carregando && !itens && <p className="carregando">Carregando…</p>}
      {itens?.length === 0 && <p className="vazio">Nada cadastrado ainda.</p>}
      {itens?.length > 0 && (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                {colunas.map((coluna) => (
                  <th key={coluna.titulo} className={coluna.numero ? 'numero' : undefined}>{coluna.titulo}</th>
                ))}
                <th className="acoes">Ações</th>
              </tr>
            </thead>
            <tbody>
              {itens.map((item) => (
                <tr key={item.id}>
                  {colunas.map((coluna) => (
                    <td key={coluna.titulo} className={coluna.numero ? 'numero' : undefined}>{coluna.valor(item)}</td>
                  ))}
                  <td className="acoes">
                    <div className="grupo-botoes">
                      <button type="button" className="botao" onClick={() => abrirEdicao(item)}>Editar</button>
                      <button type="button" className="botao botao-perigo" onClick={() => excluir(item)}>Excluir</button>
                    </div>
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
