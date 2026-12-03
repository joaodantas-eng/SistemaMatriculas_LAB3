import CadastroGenerico from '../../componentes/CadastroGenerico.jsx'

const campos = [
  { nome: 'nome', rotulo: 'Nome do curso', obrigatorio: true },
  { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
]

const colunas = [
  { titulo: 'Curso', valor: (curso) => <strong>{curso.nome}</strong> },
  { titulo: 'Créditos', valor: (curso) => curso.creditos, numero: true },
  { titulo: 'Disciplinas', valor: (curso) => curso.totalDisciplinas, numero: true },
]

export default function Cursos() {
  return (
    <CadastroGenerico
      titulo="Cursos"
      descricao="Cada curso tem um nome, um número de créditos e é formado por várias disciplinas."
      caminho="/secretaria/cursos"
      nomeItem="Curso"
      campos={campos}
      colunas={colunas}
    />
  )
}
