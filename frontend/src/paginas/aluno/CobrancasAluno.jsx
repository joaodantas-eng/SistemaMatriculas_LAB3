import { useDados } from '../../servicos/useDados.js'
import { formatarDataHora, formatarMoeda } from '../../servicos/formatos.js'
import Aviso from '../../componentes/Aviso.jsx'

export default function CobrancasAluno() {
  const { dados: cobrancas, erro, carregando } = useDados('/aluno/cobrancas')

  if (carregando && !cobrancas) {
    return <p className="carregando">Carregando…</p>
  }

  return (
    <>
      <div className="cabecalho-pagina">
        <div>
          <h1>Cobranças</h1>
          <p className="subtitulo">O que o sistema de matrículas enviou ao sistema de cobranças em cada semestre.</p>
        </div>
      </div>
      <Aviso>{erro}</Aviso>
      {cobrancas?.length === 0 && <p className="vazio">Nenhuma cobrança foi gerada ainda.</p>}
      <div className="lista-cartoes">
        {cobrancas?.map((cobranca) => (
          <article key={cobranca.semestre} className="cartao">
            <header className="cartao-cabecalho">
              <h2>Semestre {cobranca.semestre}</h2>
              <span className="valor-total">{formatarMoeda(cobranca.valorTotal)}</span>
            </header>
            {cobranca.itens.length === 0 ? (
              <p className="nota">Nenhuma disciplina ativa neste semestre.</p>
            ) : (
              <ul className="itens-cobranca">
                {cobranca.itens.map((item) => (
                  <li key={item.turmaId}>
                    <span>{item.disciplina}</span>
                    <span>{formatarMoeda(item.valor)}</span>
                  </li>
                ))}
              </ul>
            )}
            <p className="nota">Última notificação: {formatarDataHora(cobranca.notificadaEm)}</p>
          </article>
        ))}
      </div>
    </>
  )
}
