import type { PlayerRating, RatingComponent } from '@/features/ratings/api';

export interface ComparisonRow {
  name: string;
  first: number | null;
  second: number | null;
  max: number;
}

const COMPONENT_SCALE = 100;
const DEFAULT_RATING_SCALE = 100;

function scoresOf(rating: PlayerRating | null): Map<string, number> {
  const components: RatingComponent[] = rating?.components ?? [];
  const attributes = components.find(({ name }) => name === 'ATTRIBUTE')?.children ?? [];
  return new Map([...components, ...attributes].map(({ name, score }) => [name, score]));
}

/** Une os itens dos dois jogadores: goleiros e jogadores de linha têm atributos diferentes. */
export function compareRatings(
  first: PlayerRating | null,
  second: PlayerRating | null,
): ComparisonRow[] {
  const firstScores = scoresOf(first);
  const secondScores = scoresOf(second);
  const names = new Set([...firstScores.keys(), ...secondScores.keys()]);
  return [
    {
      name: 'POWER_RATING',
      first: first?.rating ?? null,
      second: second?.rating ?? null,
      max: (first ?? second)?.run.scale ?? DEFAULT_RATING_SCALE,
    },
    ...[...names].map((name) => ({
      name,
      first: firstScores.get(name) ?? null,
      second: secondScores.get(name) ?? null,
      max: COMPONENT_SCALE,
    })),
  ];
}
