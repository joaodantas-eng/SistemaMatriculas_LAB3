const CHAVE_SESSAO = 'sistema-matriculas:sessao'

export function lerSessaoSalva() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE_SESSAO))
  } catch {
    return null
  }
}

export function salvarSessao(sessao) {
  if (sessao) {
    localStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao))
  } else {
    localStorage.removeItem(CHAVE_SESSAO)
  }
}

let aoExpirarSessao = () => {}

export function definirAoExpirarSessao(funcao) {
  aoExpirarSessao = funcao
}

export async function requisitar(caminho, { metodo = 'GET', corpo } = {}) {
  const sessao = lerSessaoSalva()
  const cabecalhos = { 'Content-Type': 'application/json' }
  if (sessao?.token) {
    cabecalhos.Authorization = `Bearer ${sessao.token}`
  }
  const resposta = await fetch(`/api${caminho}`, {
    method: metodo,
    headers: cabecalhos,
    body: corpo === undefined ? undefined : JSON.stringify(corpo),
  })
  if (resposta.status === 401 && sessao?.token) {
    aoExpirarSessao()
  }
  if (resposta.status === 204) {
    return null
  }
  const dados = await resposta.json().catch(() => null)
  if (!resposta.ok) {
    throw new Error(dados?.mensagem || 'Não foi possível concluir a operação')
  }
  return dados
}

export const api = {
  ler: (caminho) => requisitar(caminho),
  criar: (caminho, corpo) => requisitar(caminho, { metodo: 'POST', corpo }),
  atualizar: (caminho, corpo) => requisitar(caminho, { metodo: 'PUT', corpo }),
  excluir: (caminho) => requisitar(caminho, { metodo: 'DELETE' }),
}
