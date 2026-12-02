import { useState } from 'react'
import { useSessao } from '../servicos/sessao.jsx'
import Aviso from '../componentes/Aviso.jsx'

export default function Login() {
  const { entrar } = useSessao()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    setEnviando(true)
    setErro('')
    try {
      await entrar(login, senha)
    } catch (falha) {
      setErro(falha.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="tela-login">
      <section className="cartao-login">
        <div className="marca marca-grande">
          <img src="/icone.svg" alt="" width="40" height="40" />
          <div>
            <h1>Sistema de Matrículas</h1>
            <p>Alunos, professores e secretaria entram com usuário e senha.</p>
          </div>
        </div>
        <form onSubmit={enviar} className="formulario">
          <label>
            Usuário
            <input value={login} onChange={(evento) => setLogin(evento.target.value)} autoComplete="username" autoFocus required />
          </label>
          <label>
            Senha
            <input type="password" value={senha} onChange={(evento) => setSenha(evento.target.value)} autoComplete="current-password" required />
          </label>
          <Aviso>{erro}</Aviso>
          <button type="submit" className="botao botao-principal" disabled={enviando}>
            {enviando ? 'Entrando…' : 'Entrar'}
          </button>
        </form>
      </section>
    </div>
  )
}
