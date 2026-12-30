import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { RouterProvider } from 'react-router';
import { ApiError } from '@/shared/api/http';
import { router } from './router';

const MAX_RETRIES = 2;

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60_000,
      // Erros 4xx não mudam ao repetir a mesma requisição.
      retry: (failures, error) =>
        !(error instanceof ApiError && error.status < 500) && failures < MAX_RETRIES,
    },
  },
});

export function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={router} />
    </QueryClientProvider>
  );
}
