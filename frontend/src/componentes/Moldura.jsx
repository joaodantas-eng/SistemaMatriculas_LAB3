import { NavLink, Outlet } from 'react-router-dom'
import { useSessao } from '../servicos/sessao.jsx'
import { nomesPerfil } from '../servicos/formatos.js'

const menus = {
  ALUNO: [
    { para: '/aluno', texto: 'Matrícula' },
    { para: '/aluno/historico', texto: 'Histórico' },
    { para: '/aluno/cobrancas', texto: 'Cobranças' },
  ],
  PROFESSOR: [{ para: '/professor', texto: 'Minhas turmas' }],
  SECRETARIA: [
    { para: '/secretaria', texto: 'Currículos' },
    { para: '/secretaria/cursos', texto: 'Cursos' },
    { para: '/secretaria/disciplinas', texto: 'Disciplinas' },
    { para: '/secretaria/professores', texto: 'Professores' },
    { para: '/secretaria/alunos', texto: 'Alunos' },
  ],
}

export default function Moldura() {
  const { sessao, sair } = useSessao()
  const itens = menus[sessao.perfil] ?? []

  return (
    <div className="moldura">
      <header className="topo">
        <div className="topo-conteudo">
          <div className="marca">
            <img src="/icone.svg" alt="" width="28" height="28" />
            <span>Sistema de Matrículas</span>
          </div>
          <nav className="menu" aria-label="Navegação principal">
            {itens.map((item) => (
              <NavLink key={item.para} to={item.para} end className={({ isActive }) => (isActive ? 'ativo' : '')}>
                {item.texto}
              </NavLink>
            ))}
          </nav>
          <div className="usuario">
            <span className="usuario-nome">
              {sessao.nome}
              <small>{nomesPerfil[sessao.perfil]}</small>
            </span>
            <button type="button" className="botao botao-discreto" onClick={sair}>
              Sair
            </button>
          </div>
        </div>
      </header>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  )
}
