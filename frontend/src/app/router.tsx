import { createBrowserRouter } from 'react-router';
import { Loading } from '@/shared/ui/Feedback';
import { Layout } from './Layout';
import { NotFoundPage, RouteErrorPage } from './ErrorPages';

export const router = createBrowserRouter([
  {
    element: <Layout />,
    errorElement: <RouteErrorPage />,
    hydrateFallbackElement: <Loading />,
    children: [
      {
        index: true,
        lazy: async () => ({
          Component: (await import('@/features/dashboard/DashboardPage')).DashboardPage,
        }),
      },
      {
        path: 'jogadores',
        lazy: async () => ({
          Component: (await import('@/features/ratings/PlayerRankingPage')).PlayerRankingPage,
        }),
      },
      {
        path: 'jogadores/:playerId',
        lazy: async () => ({
          Component: (await import('@/features/player/PlayerPage')).PlayerPage,
        }),
      },
      {
        path: 'times',
        lazy: async () => ({
          Component: (await import('@/features/ratings/TeamRankingPage')).TeamRankingPage,
        }),
      },
      {
        path: 'comparar',
        lazy: async () => ({
          Component: (await import('@/features/compare/ComparePage')).ComparePage,
        }),
      },
      {
        path: 'formula',
        lazy: async () => ({
          Component: (await import('@/features/formula/FormulaPage')).FormulaPage,
        }),
      },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
]);
