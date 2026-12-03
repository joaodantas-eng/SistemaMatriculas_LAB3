import { useEffect } from 'react'

export function useTeclaEsc(ativo, aoPressionar) {
  useEffect(() => {
    if (!ativo) {
      return undefined
    }
    function aoTeclar(evento) {
      if (evento.key === 'Escape') {
        aoPressionar()
      }
    }
    document.addEventListener('keydown', aoTeclar)
    return () => document.removeEventListener('keydown', aoTeclar)
  }, [ativo, aoPressionar])
}
