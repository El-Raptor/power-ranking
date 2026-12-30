import { expect, it } from 'vitest';
import { mediaUrl } from './mediaUrl';

it('serve as imagens da fonte pelo próprio app', () => {
  expect(mediaUrl('https://media.api-sports.io/football/teams/121.png')).toBe(
    '/media/football/teams/121.png',
  );
});

it('mantém os demais endereços e a ausência de imagem', () => {
  expect(mediaUrl('https://exemplo.test/a.png')).toBe('https://exemplo.test/a.png');
  expect(mediaUrl(null)).toBeNull();
});
