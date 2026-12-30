import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { expect, it, vi } from 'vitest';
import type { CollectionTarget } from './api';
import { CollectionPanel } from './CollectionPanel';

function target(year: number, changes: Partial<CollectionTarget> = {}): CollectionTarget {
  return {
    source: 'API_FOOTBALL',
    name: 'Brasil: Série A',
    year,
    availability: 'AVAILABLE',
    teams: 0,
    finishedMatches: 0,
    matchStatisticsAvailable: true,
    resources: [],
    ...changes,
  };
}

it('resume as temporadas fora do plano e mantém na tabela as que já têm dados', async () => {
  const targets = [
    target(2026, { availability: 'SEASON_NOT_COVERED' }),
    target(2025, { availability: 'SEASON_NOT_COVERED', teams: 20 }),
    target(2024),
  ];
  vi.stubGlobal('fetch', () => Promise.resolve(Response.json({ running: false, targets })));

  render(
    <QueryClientProvider client={new QueryClient()}>
      <CollectionPanel />
    </QueryClientProvider>,
  );

  await screen.findByText(/1 temporada de 2026/);
  expect(screen.queryByRole('rowheader', { name: 'Brasil: Série A 2025' })).not.toBeNull();
  expect(screen.queryByRole('rowheader', { name: 'Brasil: Série A 2024' })).not.toBeNull();
  expect(screen.queryByRole('rowheader', { name: 'Brasil: Série A 2026' })).toBeNull();
});
