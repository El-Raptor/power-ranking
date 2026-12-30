import { Link } from 'react-router';
import { EmptyState } from '@/shared/ui/Feedback';

export function NotFoundPage() {
  return (
    <EmptyState title="Página não encontrada">
      <Link to="/">Voltar ao painel</Link>
    </EmptyState>
  );
}

export function RouteErrorPage() {
  return (
    <EmptyState title="Algo deu errado ao abrir esta página">
      <a href="/">Recarregar o app</a>
    </EmptyState>
  );
}
