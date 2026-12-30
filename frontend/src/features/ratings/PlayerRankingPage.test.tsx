import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { expect, it, vi } from 'vitest';
import { SeasonProvider } from '@/features/season/SeasonProvider';
import { PlayerRankingPage } from './PlayerRankingPage';

const RANKING = {
  run: {
    formulaVersion: '0.1.0',
    formulaName: 'Provisória',
    formulaProvisional: true,
    scale: 100,
    calculatedAt: '2026-01-01T12:00:00Z',
    consolidatedData: false,
  },
  page: {
    items: [
      {
        rank: 1,
        player: { id: 7, name: 'Kauê Brasa', photoUrl: null },
        team: { id: 3, name: 'Aurora FC' },
        position: 'FORWARD',
        minutes: 1800,
        rating: 81.42,
        provisional: false,
      },
    ],
    page: 0,
    size: 25,
    totalItems: 1,
    totalPages: 1,
  },
};

function stubApi(ranking: () => Response) {
  const fetchMock = vi.fn((url: string) => {
    if (url.startsWith('/api/rankings')) return Promise.resolve(ranking());
    if (url.endsWith('/seasons'))
      return Promise.resolve(Response.json([{ id: 10, year: 2024, name: '2024' }]));
    if (url.endsWith('/teams'))
      return Promise.resolve(Response.json([{ id: 3, name: 'Aurora FC' }]));
    return Promise.resolve(
      Response.json([{ id: 1, name: 'Liga', type: 'LEAGUE', country: null, source: 'DEMO' }]),
    );
  });
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

function renderPage() {
  render(
    <QueryClientProvider
      client={new QueryClient({ defaultOptions: { queries: { retry: false } } })}
    >
      <MemoryRouter>
        <SeasonProvider>
          <PlayerRankingPage />
        </SeasonProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

it('mostra o ranking e avisa que os pesos são provisórios', async () => {
  stubApi(() => Response.json(RANKING));
  renderPage();

  expect(await screen.findByRole('link', { name: 'Kauê Brasa' })).toBeTruthy();
  expect(screen.getByText('81,4')).toBeTruthy();
  expect(screen.getByText('Pesos provisórios')).toBeTruthy();
  expect(screen.getByText('Dados parciais')).toBeTruthy();
});

it('repassa os filtros para a API', async () => {
  const fetchMock = stubApi(() => Response.json(RANKING));
  renderPage();

  await userEvent.selectOptions(await screen.findByLabelText('Posição'), 'FORWARD');
  await userEvent.type(screen.getByLabelText('Nome'), 'kau');

  await waitFor(() =>
    expect(fetchMock.mock.calls.map(([url]) => url)).toContainEqual(
      expect.stringMatching(/seasonId=10&position=FORWARD&name=kau/),
    ),
  );
});

it('explica quando a temporada ainda não tem ranking', async () => {
  stubApi(() => Response.json({ detail: 'Sem ranking' }, { status: 404 }));
  renderPage();

  expect(await screen.findByText('Ranking ainda não calculado')).toBeTruthy();
});
