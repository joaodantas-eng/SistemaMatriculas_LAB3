import CadastroGenerico from '../../componentes/CadastroGenerico.jsx'
import { useDados } from '../../servicos/useDados.js'

const colunas = [
  { titulo: 'Código', valor: (disciplina) => disciplina.codigo },
  { titulo: 'Disciplina', valor: (disciplina) => <strong>{disciplina.nome}</strong> },
  { titulo: 'Curso', valor: (disciplina) => disciplina.curso },
  { titulo: 'Créditos', valor: (disciplina) => disciplina.creditos, numero: true },
]

export default function Disciplinas() {
  const { dados: cursos } = useDados('/secretaria/cursos')
  const campos = [
    { nome: 'codigo', rotulo: 'Código', obrigatorio: true },
    { nome: 'nome', rotulo: 'Nome', obrigatorio: true },
    { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', obrigatorio: true },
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
      titulo="Disciplinas"
      caminho="/secretaria/disciplinas"
      nomeItem="Disciplina"
      feminino
      campos={campos}
      colunas={colunas}
    />
  )
}
