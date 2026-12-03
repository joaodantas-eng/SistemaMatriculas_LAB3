import { Navigate, Route, Routes } from 'react-router-dom'
import Moldura from './componentes/Moldura.jsx'
import { useSessao } from './servicos/sessao.jsx'
import Login from './paginas/Login.jsx'
import PainelAluno from './paginas/aluno/PainelAluno.jsx'
import HistoricoAluno from './paginas/aluno/HistoricoAluno.jsx'
import CobrancasAluno from './paginas/aluno/CobrancasAluno.jsx'
import TurmasProfessor from './paginas/professor/TurmasProfessor.jsx'
import VisaoGeral from './paginas/secretaria/VisaoGeral.jsx'
import Curriculos from './paginas/secretaria/Curriculos.jsx'
import Cursos from './paginas/secretaria/Cursos.jsx'
import Disciplinas from './paginas/secretaria/Disciplinas.jsx'
import Professores from './paginas/secretaria/Professores.jsx'
import Alunos from './paginas/secretaria/Alunos.jsx'

const inicioPorPerfil = {
  ALUNO: '/aluno',
  PROFESSOR: '/professor',
  SECRETARIA: '/secretaria',
}

function SomentePerfil({ perfil, children }) {
  const { sessao } = useSessao()
  if (!sessao) {
    return <Navigate to="/login" replace />
  }
  if (sessao.perfil !== perfil) {
    return <Navigate to={inicioPorPerfil[sessao.perfil]} replace />
  }
  return children
}

export default function App() {
  const { sessao } = useSessao()
  const inicio = sessao ? inicioPorPerfil[sessao.perfil] : '/login'

  return (
    <Routes>
      <Route path="/login" element={sessao ? <Navigate to={inicio} replace /> : <Login />} />
      <Route element={sessao ? <Moldura /> : <Navigate to="/login" replace />}>
        <Route path="/aluno" element={<SomentePerfil perfil="ALUNO"><PainelAluno /></SomentePerfil>} />
        <Route path="/aluno/historico" element={<SomentePerfil perfil="ALUNO"><HistoricoAluno /></SomentePerfil>} />
        <Route path="/aluno/cobrancas" element={<SomentePerfil perfil="ALUNO"><CobrancasAluno /></SomentePerfil>} />
        <Route path="/professor" element={<SomentePerfil perfil="PROFESSOR"><TurmasProfessor /></SomentePerfil>} />
        <Route path="/secretaria" element={<SomentePerfil perfil="SECRETARIA"><VisaoGeral /></SomentePerfil>} />
        <Route path="/secretaria/curriculos" element={<SomentePerfil perfil="SECRETARIA"><Curriculos /></SomentePerfil>} />
        <Route path="/secretaria/cursos" element={<SomentePerfil perfil="SECRETARIA"><Cursos /></SomentePerfil>} />
        <Route path="/secretaria/disciplinas" element={<SomentePerfil perfil="SECRETARIA"><Disciplinas /></SomentePerfil>} />
        <Route path="/secretaria/professores" element={<SomentePerfil perfil="SECRETARIA"><Professores /></SomentePerfil>} />
        <Route path="/secretaria/alunos" element={<SomentePerfil perfil="SECRETARIA"><Alunos /></SomentePerfil>} />
      </Route>
      <Route path="*" element={<Navigate to={inicio} replace />} />
    </Routes>
  )
}
