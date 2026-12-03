import CadastroGenerico from '../../componentes/CadastroGenerico.jsx'

const campos = [
  { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
  { nome: 'login', rotulo: 'Usuário de acesso', obrigatorio: true },
  { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true },
  { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
  { nome: 'titulacao', rotulo: 'Titulação' },
]

const colunas = [
  { titulo: 'Professor', valor: (professor) => <strong>{professor.nome}</strong> },
  { titulo: 'Usuário', valor: (professor) => professor.login },
  { titulo: 'E-mail', valor: (professor) => professor.email },
  { titulo: 'Titulação', valor: (professor) => professor.titulacao },
]

export default function Professores() {
  return (
    <CadastroGenerico
      titulo="Professores"
      caminho="/secretaria/professores"
      nomeItem="Professor"
      campos={campos}
      colunas={colunas}
    />
  )
}
