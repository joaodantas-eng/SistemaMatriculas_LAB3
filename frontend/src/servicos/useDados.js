import { useCallback, useEffect, useState } from 'react'
import { api } from './api.js'

export function useDados(caminho) {
  const [dados, setDados] = useState(null)
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(true)

  const recarregar = useCallback(async () => {
    if (!caminho) {
      return
    }
    setCarregando(true)
    try {
      setDados(await api.ler(caminho))
      setErro('')
    } catch (falha) {
      setErro(falha.message)
    } finally {
      setCarregando(false)
    }
  }, [caminho])

  useEffect(() => {
    recarregar()
  }, [recarregar])

  return { dados, erro, carregando, recarregar }
}
