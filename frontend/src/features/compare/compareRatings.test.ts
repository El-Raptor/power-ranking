import { expect, it } from 'vitest';
import type { PlayerRating, RatingComponent } from '@/features/ratings/api';
import { compareRatings } from './compareRatings';

const component = (
  name: string,
  score: number,
  children: RatingComponent[] = [],
): RatingComponent => ({ name, score, children, rawValue: null, weight: 1, contribution: score });

const ratingWith = (rating: number, attribute: string): PlayerRating => ({
  run: {
    formulaVersion: '0.1.0',
    formulaName: 'Teste',
    formulaProvisional: true,
    scale: 100,
    calculatedAt: '2026-01-01T00:00:00Z',
    consolidatedData: true,
  },
  season: { id: 1, year: 2024, competition: 'Liga' },
  team: { id: 1, name: 'Time', country: null, logoUrl: null },
  position: 'FORWARD',
  minutes: 900,
  rating,
  provisional: false,
  competitionFactor: 1,
  components: [component('ATTRIBUTE', 60, [component(attribute, 70)])],
});

it('mantém itens que só um dos jogadores tem', () => {
  const rows = compareRatings(ratingWith(80, 'ATTACKING'), ratingWith(75, 'SHOT_STOPPING'));

  expect(rows.map(({ name, first, second }) => [name, first, second])).toEqual([
    ['POWER_RATING', 80, 75],
    ['ATTRIBUTE', 60, 60],
    ['ATTACKING', 70, null],
    ['SHOT_STOPPING', null, 70],
  ]);
});
