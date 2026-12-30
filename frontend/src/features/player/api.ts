import { queryOptions } from '@tanstack/react-query';
import { httpGet } from '@/shared/api/http';
import type { Player, Team } from '@/shared/api/types';

/** Nulo significa que a fonte não informou o valor. */
export interface StatLine {
  minutes: number;
  goals: number | null;
  assists: number | null;
  shots: number | null;
  shotsOnTarget: number | null;
  passes: number | null;
  keyPasses: number | null;
  tackles: number | null;
  interceptions: number | null;
  duels: number | null;
  duelsWon: number | null;
  dribblesCompleted: number | null;
  yellowCards: number | null;
  redCards: number | null;
  saves: number | null;
  goalsConceded: number | null;
  sourceRating: number | null;
}

export interface SeasonStatistics {
  competition: string;
  team: Team;
  appearances: number;
  stats: StatLine;
}

export interface MatchStatistics {
  match: {
    id: number;
    round: string | null;
    kickoffAt: string | null;
    homeTeam: Team;
    awayTeam: Team;
    homeScore: number | null;
    awayScore: number | null;
  };
  team: Team;
  stats: StatLine;
}

export const playerQuery = (playerId: number) =>
  queryOptions({
    queryKey: ['players', playerId],
    queryFn: ({ signal }) => httpGet<Player>(`/players/${playerId}`, {}, signal),
  });

export const seasonStatisticsQuery = (playerId: number, seasonId: number) =>
  queryOptions({
    queryKey: ['players', playerId, 'statistics', seasonId],
    queryFn: ({ signal }) =>
      httpGet<SeasonStatistics[]>(`/players/${playerId}/statistics`, { seasonId }, signal),
  });

export const matchStatisticsQuery = (playerId: number, seasonId: number) =>
  queryOptions({
    queryKey: ['players', playerId, 'matches', seasonId],
    queryFn: ({ signal }) =>
      httpGet<MatchStatistics[]>(`/players/${playerId}/matches`, { seasonId }, signal),
  });
