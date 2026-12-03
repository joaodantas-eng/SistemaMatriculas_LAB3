import { useEffect, useRef, useState } from 'react'
import { useTeclaEsc } from './useTeclaEsc.js'

export default function MenuSuspenso({ rotulo, opcoes, desabilitado = false, classeBotao = 'botao botao-pequeno botao-principal' }) {
  const [aberto, setAberto] = useState(false)
  const raiz = useRef(null)
  useTeclaEsc(aberto, () => setAberto(false))

  useEffect(() => {
    if (!aberto) {
      return undefined
    }
    function aoClicarFora(evento) {
      if (!raiz.current?.contains(evento.target)) {
        setAberto(false)
      }
    }
    document.addEventListener('mousedown', aoClicarFora)
    return () => document.removeEventListener('mousedown', aoClicarFora)
  }, [aberto])

  return (
    <div className="menu-suspenso" ref={raiz}>
      <button
        type="button"
        className={classeBotao}
        aria-haspopup="menu"
        aria-expanded={aberto}
        disabled={desabilitado}
        onClick={() => setAberto(!aberto)}
      >
        {rotulo}
      </button>
      {aberto && (
        <div className="menu-suspenso-lista" role="menu">
          {opcoes.map((opcao) => (
            <button
              key={opcao.titulo}
              type="button"
              role="menuitem"
              className="menu-suspenso-opcao"
              disabled={opcao.desabilitada}
              onClick={() => {
                setAberto(false)
                opcao.executar()
              }}
            >
              <strong>{opcao.titulo}</strong>
              {opcao.descricao && <small>{opcao.descricao}</small>}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
