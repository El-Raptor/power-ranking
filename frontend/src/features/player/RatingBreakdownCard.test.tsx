import { render, screen } from '@testing-library/react';
import { expect, it } from 'vitest';
import type { PlayerRating } from '@/features/ratings/api';
import { RatingBreakdownCard } from './RatingBreakdownCard';

function ratingWith(competitionFactor: number): PlayerRating {
  return {
    run: {
      formulaVersion: '0.2.0',
      formulaName: 'Provisória',
      formulaProvisional: true,
      scale: 100,
      calculatedAt: '2026-01-01T12:00:00Z',
      consolidatedData: false,
    },
    season: { id: 1, year: 2024, competition: 'Ranking geral' },
    team: { id: 1, name: 'Time 1' } as PlayerRating['team'],
    position: 'FORWARD',
    minutes: 1800,
    rating: 80 * competitionFactor,
    provisional: false,
    competitionFactor,
    components: [
      { name: 'ATTRIBUTE', rawValue: null, score: 80, weight: 1, contribution: 80, children: [] },
    ],
  };
}

it('explica o ajuste pela força das competições', () => {
  render(<RatingBreakdownCard rating={ratingWith(0.7)} />);

  expect(screen.getByText(/Os componentes somam 80,0 pontos/)).toBeTruthy();
  expect(screen.getByText('70%')).toBeTruthy();
});

it('omite o ajuste quando ele não muda o rating', () => {
  render(<RatingBreakdownCard rating={ratingWith(1)} />);

  expect(screen.queryByText(/Os componentes somam/)).toBeNull();
});
