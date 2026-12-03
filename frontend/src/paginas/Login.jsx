import { useState } from 'react'
import { useSessao } from '../servicos/sessao.jsx'
import Aviso from '../componentes/Aviso.jsx'

const contasExemplo = [
  { perfil: 'aluna', login: 'mariana', senha: '123456' },
  { perfil: 'professora', login: 'ana.ribeiro', senha: '123456' },
  { perfil: 'secretaria', login: 'secretaria', senha: 'secretaria123' },
]

const mostrarContasExemplo = import.meta.env.VITE_CONTAS_EXEMPLO !== 'false'

export default function Login() {
  const { entrar, avisoLogin } = useSessao()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  async function entrarCom(usuario, senhaInformada) {
    setEnviando(true)
    setErro('')
    try {
      await entrar(usuario, senhaInformada)
    } catch (falha) {
      setErro(falha.message)
    } finally {
      setEnviando(false)
    }
  }

  function enviar(evento) {
    evento.preventDefault()
    entrarCom(login, senha)
  }

  function usarConta(conta) {
    setLogin(conta.login)
    setSenha(conta.senha)
    entrarCom(conta.login, conta.senha)
  }

  return (
    <div className="tela-login">
      <section className="login-lado">
        <div className="nome-sistema">
          <strong>Matrículas</strong>
          <small>PUC Minas</small>
        </div>
        <div>
          <h1>Matrícula do semestre, num lugar só.</h1>
          <p>Alunos escolhem as disciplinas, professores acompanham as turmas e a secretaria monta o currículo e fecha o período.</p>
        </div>
        <small>Laboratório de Desenvolvimento e Integração de Aplicações Web</small>
      </section>
      <section className="login-formulario">
        <div className="cartao-login">
          <div>
            <h2>Entrar</h2>
            <p className="subtitulo">Use o usuário e a senha que a secretaria cadastrou para você.</p>
          </div>
          <Aviso tipo="atencao">{avisoLogin}</Aviso>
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
          {mostrarContasExemplo && (
            <div className="contas-exemplo">
              <p>Para testar, entre com uma conta de exemplo:</p>
              <div className="grupo-botoes">
                {contasExemplo.map((conta) => (
                  <button key={conta.login} type="button" className="botao botao-pequeno" disabled={enviando} onClick={() => usarConta(conta)}>
                    Entrar como {conta.perfil}
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>
      </section>
    </div>
  )
}
