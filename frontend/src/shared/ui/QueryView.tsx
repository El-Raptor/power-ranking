import type { UseQueryResult } from '@tanstack/react-query';
import type { ReactNode } from 'react';
import { ErrorState, Loading } from './Feedback';

interface QueryViewProps<T> {
  query: UseQueryResult<T, Error>;
  children: (data: T) => ReactNode;
  /** Tratamento específico para um erro; nulo mantém a mensagem padrão. */
  renderError?: (error: Error) => ReactNode;
}

/** Trata carregamento e erro em um só lugar; quem usa só descreve o caso de sucesso. */
export function QueryView<T>({ query, children, renderError }: QueryViewProps<T>) {
  if (query.data !== undefined) {
    return children(query.data);
  }
  if (query.error) {
    return (
      renderError?.(query.error) ?? (
        <ErrorState error={query.error} onRetry={() => void query.refetch()} />
      )
    );
  }
  return <Loading />;
}
