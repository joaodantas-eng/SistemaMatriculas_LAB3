export const MAXIMO_ALUNOS = 60
export const MINIMO_ALUNOS = 3

export function situacaoOcupacao(inscritos) {
  if (inscritos >= MAXIMO_ALUNOS) {
    return { classe: 'quase', aviso: 'Turma lotada' }
  }
  if (inscritos >= MAXIMO_ALUNOS - 10) {
    return { classe: 'quase', aviso: `Restam ${MAXIMO_ALUNOS - inscritos} vagas` }
  }
  if (inscritos < MINIMO_ALUNOS) {
    const faltam = MINIMO_ALUNOS - inscritos
    return { classe: 'abaixo', aviso: `Precisa de mais ${faltam} ${faltam === 1 ? 'aluno' : 'alunos'} para acontecer` }
  }
  return { classe: '', aviso: '' }
}

export default function BarraOcupacao({ inscritos, comTexto = true, comAviso = true }) {
  const { classe, aviso } = situacaoOcupacao(inscritos)
  const largura = Math.max((inscritos / MAXIMO_ALUNOS) * 100, 1.5)
  return (
    <div className="ocupacao">
      {comTexto && (
        <span>
          <strong>{inscritos}</strong> de {MAXIMO_ALUNOS} alunos
        </span>
      )}
      <div
        className={`barra ${classe}`}
        role="meter"
        aria-label="Ocupação da turma"
        aria-valuemin={0}
        aria-valuemax={MAXIMO_ALUNOS}
        aria-valuenow={inscritos}
      >
        <span style={{ width: `${largura}%` }} />
      </div>
      {comAviso && aviso && <span className={`ocupacao-aviso ${classe}`}>{aviso}</span>}
    </div>
  )
}
