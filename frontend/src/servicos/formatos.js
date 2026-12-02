const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const dataHora = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' })

export function formatarMoeda(valor) {
  return moeda.format(Number(valor ?? 0))
}

export function formatarDataHora(texto) {
  return texto ? dataHora.format(new Date(texto)) : '—'
}

export const nomesSituacao = {
  ABERTA: 'Inscrições abertas',
  LOTADA: 'Lotada',
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada',
  ABERTO: 'Matrículas abertas',
  ENCERRADO: 'Período encerrado',
  DISCIPLINA_CANCELADA: 'Disciplina cancelada',
}

export const nomesTipo = {
  OBRIGATORIA: 'Obrigatória',
  OPTATIVA: 'Optativa',
}

export const nomesPerfil = {
  ALUNO: 'Aluno',
  PROFESSOR: 'Professor',
  SECRETARIA: 'Secretaria',
}
