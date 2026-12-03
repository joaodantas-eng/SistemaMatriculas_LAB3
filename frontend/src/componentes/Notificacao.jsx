import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react'

const ContextoNotificacao = createContext(null)
const DURACAO = 6000

export function ProvedorNotificacao({ children }) {
  const [atual, setAtual] = useState(null)
  const temporizador = useRef(null)

  const fechar = useCallback(() => {
    clearTimeout(temporizador.current)
    setAtual(null)
  }, [])

  const notificar = useCallback((texto, acao) => {
    clearTimeout(temporizador.current)
    setAtual({ texto, acao, chave: Date.now() })
    temporizador.current = setTimeout(() => setAtual(null), DURACAO)
  }, [])

  useEffect(() => () => clearTimeout(temporizador.current), [])

  const valor = useMemo(() => ({ notificar, fechar }), [notificar, fechar])

  return (
    <ContextoNotificacao.Provider value={valor}>
      {children}
      <div aria-live="polite">
        {atual && (
          <div key={atual.chave} className="notificacao" role="status">
            <span>{atual.texto}</span>
            {atual.acao && (
              <button
                type="button"
                className="link-botao"
                onClick={() => {
                  fechar()
                  atual.acao.executar()
                }}
              >
                {atual.acao.rotulo}
              </button>
            )}
            <button type="button" className="notificacao-fechar" onClick={fechar} aria-label="Fechar aviso">
              ×
            </button>
          </div>
        )}
      </div>
    </ContextoNotificacao.Provider>
  )
}

export function useNotificacao() {
  return useContext(ContextoNotificacao)
}
