import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, definirAoExpirarSessao, lerSessaoSalva, salvarSessao } from './api.js'

const ContextoSessao = createContext(null)

export function ProvedorSessao({ children }) {
  const [sessao, setSessao] = useState(lerSessaoSalva)

  const sair = useCallback(() => {
    salvarSessao(null)
    setSessao(null)
  }, [])

  useEffect(() => {
    definirAoExpirarSessao(sair)
  }, [sair])

  const entrar = useCallback(async (login, senha) => {
    const resposta = await api.criar('/autenticacao/login', { login, senha })
    salvarSessao(resposta)
    setSessao(resposta)
    return resposta
  }, [])

  const valor = useMemo(() => ({ sessao, entrar, sair }), [sessao, entrar, sair])
  return <ContextoSessao.Provider value={valor}>{children}</ContextoSessao.Provider>
}

export function useSessao() {
  return useContext(ContextoSessao)
}
