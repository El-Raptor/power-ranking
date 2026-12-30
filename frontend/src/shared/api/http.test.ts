import { expect, it, vi } from 'vitest';
import { ApiError, httpGet } from './http';

it('envia somente os parâmetros preenchidos', async () => {
  const fetchMock = vi.fn().mockResolvedValue(Response.json([]));
  vi.stubGlobal('fetch', fetchMock);

  await httpGet('/rankings', { seasonId: 1, name: 'São João', position: undefined, teamId: null });

  expect(fetchMock.mock.calls[0]?.[0]).toBe('/api/rankings?seasonId=1&name=S%C3%A3o+Jo%C3%A3o');
});

it('expõe a mensagem de erro do backend', async () => {
  const problem = Response.json({ detail: 'Jogador não encontrado(a): 9' }, { status: 404 });
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(problem));

  await expect(httpGet('/players/9')).rejects.toEqual(
    new ApiError(404, 'Jogador não encontrado(a): 9'),
  );
});

it('trata respostas de erro que não são JSON', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response('Bad Gateway', { status: 502 })));

  await expect(httpGet('/players/9')).rejects.toMatchObject({ status: 502 });
});
