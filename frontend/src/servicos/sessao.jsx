import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { api, definirAoExpirarSessao, lerSessaoSalva, salvarSessao } from './api.js'

const ContextoSessao = createContext(null)
const AVISO_SESSAO_EXPIRADA = 'Sua sessão expirou. Entre de novo para continuar.'

export function ProvedorSessao({ children }) {
  const [sessao, setSessao] = useState(lerSessaoSalva)
  const [avisoLogin, setAvisoLogin] = useState('')

  const sair = useCallback((aviso = '') => {
    salvarSessao(null)
    setSessao(null)
    setAvisoLogin(aviso)
  }, [])

  useEffect(() => {
    definirAoExpirarSessao(() => sair(AVISO_SESSAO_EXPIRADA))
  }, [sair])

  const entrar = useCallback(async (login, senha) => {
    const resposta = await api.criar('/autenticacao/login', { login, senha })
    salvarSessao(resposta)
    setSessao(resposta)
    setAvisoLogin('')
    return resposta
  }, [])

  const valor = useMemo(() => ({ sessao, entrar, sair, avisoLogin }), [sessao, entrar, sair, avisoLogin])
  return <ContextoSessao.Provider value={valor}>{children}</ContextoSessao.Provider>
}

export function useSessao() {
  return useContext(ContextoSessao)
}
