import '@fontsource/barlow/400.css';
import '@fontsource/barlow/500.css';
import '@fontsource/barlow/600.css';
import '@fontsource/barlow-condensed/600.css';
import '@fontsource/barlow-condensed/700.css';
import '@/styles/global.css';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { App } from '@/app/App';

const container = document.getElementById('root');
if (!container) {
  throw new Error('Elemento #root não encontrado');
}

// Uma aba aberta antes de uma atualização pede arquivos que não existem mais: recarregar resolve.
window.addEventListener('vite:preloadError', () => window.location.reload());

createRoot(container).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
