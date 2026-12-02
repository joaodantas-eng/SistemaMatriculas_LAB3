import { nomesSituacao } from '../servicos/formatos.js'

export default function Etiqueta({ situacao, texto }) {
  return <span className={`etiqueta etiqueta-${situacao.toLowerCase()}`}>{texto ?? nomesSituacao[situacao] ?? situacao}</span>
}
