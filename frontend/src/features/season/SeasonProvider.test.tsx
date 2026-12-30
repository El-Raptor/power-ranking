import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { beforeEach, expect, it, vi } from 'vitest';
import { SeasonPicker } from './SeasonPicker';
import { SeasonProvider } from './SeasonProvider';

const LEAGUE = {
  id: 1,
  name: 'Serie A',
  type: 'LEAGUE',
  country: 'Brazil',
  source: 'API_FOOTBALL',
};
const CUP = { id: 2, name: 'Libertadores', type: 'CUP', country: 'World', source: 'API_FOOTBALL' };
const COMBINED = {
  id: 3,
  name: 'Ranking geral',
  type: 'COMBINED',
  country: null,
  source: 'API_FOOTBALL',
};

beforeEach(() => localStorage.clear());

function renderPicker(competitions: object[]) {
  vi.stubGlobal('fetch', (url: string) =>
    Promise.resolve(
      Response.json(
        url.endsWith('/seasons') ? [{ id: 10, year: 2024, name: '2024' }] : competitions,
      ),
    ),
  );
  render(
    <QueryClientProvider client={new QueryClient()}>
      <SeasonProvider>
        <SeasonPicker />
      </SeasonProvider>
    </QueryClientProvider>,
  );
}

it('abre no ranking geral e não oferece copas, que não têm ranking próprio', async () => {
  renderPicker([LEAGUE, CUP, COMBINED]);

  const picker = await screen.findByLabelText<HTMLSelectElement>('Competição');
  expect(picker.value).toBe('3');
  expect([...picker.options].map((option) => option.text)).toEqual([
    'Serie A (Brazil)',
    'Ranking geral',
  ]);
});

it('abre em uma liga enquanto o ranking geral não existe', async () => {
  renderPicker([LEAGUE]);

  const picker = await screen.findByLabelText<HTMLSelectElement>('Competição');
  expect(picker.value).toBe('1');
});
