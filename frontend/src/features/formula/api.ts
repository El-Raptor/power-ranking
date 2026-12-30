import { queryOptions } from '@tanstack/react-query';
import { httpGet } from '@/shared/api/http';
import type { Position } from '@/shared/api/types';

type Weights = Record<string, number>;

export interface Formula {
  version: string;
  name: string;
  provisional: boolean;
  active: boolean;
  createdAt: string;
  parameters: {
    scale: number;
    minimumMinutes: number;
    eligibleMinutes: number;
    fullSampleMinutes: number;
    componentWeights: Weights;
    attributes: Record<string, Weights>;
    competitions: { source: string; externalId: number; name: string; strength: number }[];
    positions: Record<Position, { attributes: Weights; performance: Weights }>;
  };
}

export const formulasQuery = () =>
  queryOptions({
    queryKey: ['formulas'],
    queryFn: ({ signal }) => httpGet<Formula[]>('/formulas', {}, signal),
  });
