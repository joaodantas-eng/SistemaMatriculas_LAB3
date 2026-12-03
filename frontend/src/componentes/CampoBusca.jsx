export function normalizarBusca(texto) {
  return (texto ?? '')
    .toString()
    .normalize('NFD')
    .replace(/[̀-ͯ]/g, '')
    .toLowerCase()
    .trim()
}

export function contemBusca(busca, ...textos) {
  const termo = normalizarBusca(busca)
  return !termo || textos.some((texto) => normalizarBusca(texto).includes(termo))
}

export default function CampoBusca({ valor, aoMudar, placeholder, rotulo }) {
  return (
    <input
      type="search"
      className="campo-busca"
      value={valor}
      onChange={(evento) => aoMudar(evento.target.value)}
      placeholder={placeholder}
      aria-label={rotulo ?? placeholder}
    />
  )
}
