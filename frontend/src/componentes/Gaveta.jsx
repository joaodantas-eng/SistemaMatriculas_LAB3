import { useEffect, useId, useRef } from 'react'
import { useTeclaEsc } from './useTeclaEsc.js'

export default function Gaveta({ aberta, sobretitulo, titulo, aoFechar, rodape, children }) {
  const idTitulo = useId()
  const botaoFechar = useRef(null)
  useTeclaEsc(aberta, aoFechar)

  useEffect(() => {
    if (aberta) {
      botaoFechar.current?.focus()
    }
  }, [aberta])

  if (!aberta) {
    return null
  }

  return (
    <>
      <div className="veu" onClick={aoFechar} />
      <aside className="gaveta" role="dialog" aria-modal="true" aria-labelledby={idTitulo}>
        <header className="gaveta-topo">
          {sobretitulo && <small>{sobretitulo}</small>}
          <h2 id={idTitulo}>{titulo}</h2>
          <button ref={botaoFechar} type="button" className="link-botao gaveta-fechar" onClick={aoFechar}>
            Fechar
          </button>
        </header>
        <div className="gaveta-corpo">{children}</div>
        {rodape && <footer className="gaveta-rodape">{rodape}</footer>}
      </aside>
    </>
  )
}
