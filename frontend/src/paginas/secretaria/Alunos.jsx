import CadastroGenerico from '../../componentes/CadastroGenerico.jsx'
import { useDados } from '../../servicos/useDados.js'

const colunas = [
  { titulo: 'Matrícula', valor: (aluno) => aluno.matricula },
  { titulo: 'Aluno', valor: (aluno) => <strong>{aluno.nome}</strong> },
  { titulo: 'Usuário', valor: (aluno) => aluno.login },
  { titulo: 'Curso', valor: (aluno) => aluno.curso },
  { titulo: 'E-mail', valor: (aluno) => aluno.email },
]

export default function Alunos() {
  const { dados: cursos } = useDados('/secretaria/cursos')
  const campos = [
    { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
    { nome: 'matricula', rotulo: 'Matrícula', obrigatorio: true },
    { nome: 'login', rotulo: 'Usuário de acesso', obrigatorio: true },
    { nome: 'senha', rotulo: 'Senha', tipo: 'password', obrigatorio: true },
    { nome: 'email', rotulo: 'E-mail', tipo: 'email' },
    {
      nome: 'cursoId',
      rotulo: 'Curso',
      tipo: 'select',
      obrigatorio: true,
      opcoes: (cursos ?? []).map((curso) => ({ valor: curso.id, texto: curso.nome })),
    },
  ]
  return (
    <CadastroGenerico
      titulo="Alunos"
      caminho="/secretaria/alunos"
      nomeItem="Aluno"
      campos={campos}
      colunas={colunas}
    />
  )
}
