import { queryOptions } from '@tanstack/react-query';
import { httpGet } from '@/shared/api/http';
import type { Team } from '@/shared/api/types';

export interface Competition {
  id: number;
  name: string;
  /** CUP conta só no ranking geral, que é a competição COMBINED. */
  type: 'LEAGUE' | 'CUP' | 'COMBINED';
  country: string | null;
  logoUrl: string | null;
  source: 'DEMO' | 'API_FOOTBALL';
}

export interface Season {
  id: number;
  year: number;
  name: string;
  startDate: string | null;
  endDate: string | null;
}

export const competitionsQuery = () =>
  queryOptions({
    queryKey: ['competitions'],
    queryFn: ({ signal }) => httpGet<Competition[]>('/competitions', {}, signal),
  });

export const seasonsQuery = (competitionId: number) =>
  queryOptions({
    queryKey: ['competitions', competitionId, 'seasons'],
    queryFn: ({ signal }) =>
      httpGet<Season[]>(`/competitions/${competitionId}/seasons`, {}, signal),
  });

export const seasonTeamsQuery = (seasonId: number) =>
  queryOptions({
    queryKey: ['seasons', seasonId, 'teams'],
    queryFn: ({ signal }) => httpGet<Team[]>(`/seasons/${seasonId}/teams`, {}, signal),
  });
