import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom'
import { useSessao } from '../servicos/sessao.jsx'
import { nomesPerfil } from '../servicos/formatos.js'

const menus = {
  ALUNO: [
    {
      itens: [
        { para: '/aluno', texto: 'Matrícula' },
        { para: '/aluno/historico', texto: 'Histórico' },
        { para: '/aluno/cobrancas', texto: 'Cobranças' },
      ],
    },
  ],
  PROFESSOR: [{ itens: [{ para: '/professor', texto: 'Minhas turmas' }] }],
  SECRETARIA: [
    {
      grupo: 'Semestre',
      itens: [
        { para: '/secretaria', texto: 'Visão geral' },
        { para: '/secretaria/curriculos', texto: 'Currículos' },
      ],
    },
    {
      grupo: 'Cadastros',
      itens: [
        { para: '/secretaria/cursos', texto: 'Cursos' },
        { para: '/secretaria/disciplinas', texto: 'Disciplinas' },
        { para: '/secretaria/professores', texto: 'Professores' },
        { para: '/secretaria/alunos', texto: 'Alunos' },
      ],
    },
  ],
}

export default function Moldura() {
  const { sessao, sair } = useSessao()
  const local = useLocation()
  const [menuAberto, setMenuAberto] = useState(false)
  const grupos = menus[sessao.perfil] ?? []

  useEffect(() => {
    setMenuAberto(false)
  }, [local.pathname])

  return (
    <div className={`moldura ${menuAberto ? 'menu-aberto' : ''}`}>
      <div className="barra-celular">
        <strong>Matrículas</strong>
        <button type="button" className="botao botao-pequeno botao-discreto" aria-expanded={menuAberto} onClick={() => setMenuAberto(!menuAberto)}>
          {menuAberto ? 'Fechar menu' : 'Menu'}
        </button>
      </div>
      <div className="veu-menu" onClick={() => setMenuAberto(false)} />
      <aside className="lateral">
        <Link to="/" className="nome-sistema">
          <strong>Matrículas</strong>
          <small>PUC Minas</small>
        </Link>
        <nav className="menu" aria-label="Navegação principal">
          {grupos.map((grupo) => (
            <div key={grupo.grupo ?? 'principal'} className="menu">
              {grupo.grupo && <span className="menu-grupo">{grupo.grupo}</span>}
              {grupo.itens.map((item) => (
                <NavLink key={item.para} to={item.para} end className={({ isActive }) => (isActive ? 'ativo' : '')}>
                  {item.texto}
                </NavLink>
              ))}
            </div>
          ))}
        </nav>
        <div className="usuario">
          <strong>{sessao.nome}</strong>
          <span>{nomesPerfil[sessao.perfil]}</span>
          <br />
          <button type="button" className="botao botao-pequeno botao-discreto" onClick={() => sair()}>
            Sair
          </button>
        </div>
      </aside>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  )
}
