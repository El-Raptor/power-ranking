import type { Position } from '@/shared/api/types';

export const POSITION_LABELS: Record<Position, string> = {
  GOALKEEPER: 'Goleiro',
  DEFENDER: 'Defensor',
  MIDFIELDER: 'Meio-campista',
  FORWARD: 'Atacante',
};

export const POSITIONS = Object.keys(POSITION_LABELS) as Position[];

export function isPosition(value: string | null): value is Position {
  return value !== null && value in POSITION_LABELS;
}
