import { useEffect, useId, useRef } from 'react'
import { useTeclaEsc } from './useTeclaEsc.js'

export default function Confirmacao({
  aberta,
  titulo,
  children,
  textoConfirmar,
  textoVoltar = 'Voltar',
  perigo = false,
  ocupado = false,
  aoConfirmar,
  aoCancelar,
}) {
  const idTitulo = useId()
  const botaoVoltar = useRef(null)
  useTeclaEsc(aberta && !ocupado, aoCancelar)

  useEffect(() => {
    if (aberta) {
      botaoVoltar.current?.focus()
    }
  }, [aberta])

  if (!aberta) {
    return null
  }

  return (
    <>
      <div className="veu" onClick={ocupado ? undefined : aoCancelar} />
      <div className="janela" role="alertdialog" aria-modal="true" aria-labelledby={idTitulo}>
        <h2 id={idTitulo}>{titulo}</h2>
        <div className="janela-corpo">{children}</div>
        <div className="janela-rodape">
          <button ref={botaoVoltar} type="button" className="botao" onClick={aoCancelar} disabled={ocupado}>
            {textoVoltar}
          </button>
          <button
            type="button"
            className={`botao ${perigo ? 'botao-perigo-cheio' : 'botao-principal'}`}
            onClick={aoConfirmar}
            disabled={ocupado}
          >
            {ocupado ? 'Aguarde…' : textoConfirmar}
          </button>
        </div>
      </div>
    </>
  )
}
