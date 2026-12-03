const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })
const dataHora = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' })

export function formatarMoeda(valor) {
  return moeda.format(Number(valor ?? 0))
}

export function formatarDataHora(texto) {
  return texto ? dataHora.format(new Date(texto)) : '—'
}

const diaMes = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long' })
const hora = new Intl.DateTimeFormat('pt-BR', { hour: '2-digit', minute: '2-digit' })

export function formatarDiaMes(texto) {
  return texto ? diaMes.format(new Date(texto)) : '—'
}

export function formatarPrazo(texto) {
  if (!texto) {
    return '—'
  }
  const data = new Date(texto)
  return `${diaMes.format(data)}, ${hora.format(data)}`
}

export function plural(quantidade, singular, varios) {
  return `${quantidade} ${quantidade === 1 ? singular : varios}`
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
