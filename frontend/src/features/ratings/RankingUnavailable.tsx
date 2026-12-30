import { ApiError } from '@/shared/api/http';
import { EmptyState } from '@/shared/ui/Feedback';

/** Diferencia "ainda não calculado" de uma falha de verdade. */
export function renderRankingError(error: Error) {
  if (error instanceof ApiError && error.status === 404) {
    return (
      <EmptyState title="Ranking ainda não calculado">
        <p>
          Ele aparece quando a coleta dos elencos desta temporada terminar. Enquanto isso, você pode
          escolher outra competição no topo da página.
        </p>
      </EmptyState>
    );
  }
  return null;
}
