export default function Abas({ opcoes, valor, aoMudar, rotulo }) {
  return (
    <div className="abas" role="tablist" aria-label={rotulo}>
      {opcoes.map((opcao) => (
        <button
          key={opcao.valor}
          type="button"
          role="tab"
          aria-selected={valor === opcao.valor}
          className={valor === opcao.valor ? 'ativa' : ''}
          onClick={() => aoMudar(opcao.valor)}
        >
          {opcao.texto}
          {opcao.total !== undefined && <span>{opcao.total}</span>}
        </button>
      ))}
    </div>
  )
}
