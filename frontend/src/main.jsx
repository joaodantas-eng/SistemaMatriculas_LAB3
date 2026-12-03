import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App.jsx'
import { ProvedorSessao } from './servicos/sessao.jsx'
import { ProvedorNotificacao } from './componentes/Notificacao.jsx'
import './estilos.css'

createRoot(document.getElementById('raiz')).render(
  <StrictMode>
    <BrowserRouter>
      <ProvedorSessao>
        <ProvedorNotificacao>
          <App />
        </ProvedorNotificacao>
      </ProvedorSessao>
    </BrowserRouter>
  </StrictMode>,
)
