import { keepPreviousData, queryOptions } from '@tanstack/react-query';
import { ApiError, httpGet } from '@/shared/api/http';
import type { Page, Player, Position, Team } from '@/shared/api/types';

export interface RunInfo {
  formulaVersion: string;
  formulaName: string;
  formulaProvisional: boolean;
  scale: number;
  calculatedAt: string;
  /** Falso enquanto os totais vêm do resumo da fonte, que tem lacunas. */
  consolidatedData: boolean;
}

export interface PlayerRankingEntry {
  rank: number;
  player: Player;
  team: Team;
  position: Position;
  minutes: number;
  rating: number;
  provisional: boolean;
}

export interface PlayerRanking {
  run: RunInfo;
  page: Page<PlayerRankingEntry>;
}

export interface TeamRankingEntry {
  rank: number;
  team: Team;
  rating: number;
  ratedPlayers: number;
}

export interface TeamRanking {
  run: RunInfo;
  items: TeamRankingEntry[];
}

export interface RatingComponent {
  name: string;
  rawValue: number | null;
  score: number;
  weight: number;
  contribution: number;
  children: RatingComponent[];
}

export interface SeasonSummary {
  id: number;
  year: number;
  competition: string;
}

export interface PlayerRating {
  run: RunInfo;
  season: SeasonSummary;
  team: Team;
  position: Position;
  minutes: number;
  rating: number;
  provisional: boolean;
  /** Força média (0 a 1) das competições disputadas, já aplicada ao rating. */
  competitionFactor: number;
  components: RatingComponent[];
}

export interface CompetitionCoverage {
  name: string;
  strength: number;
  counted: boolean;
  consolidatedData: boolean;
}

export interface RatingHistoryEntry {
  run: RunInfo;
  season: SeasonSummary;
  team: Team;
  rating: number;
  provisional: boolean;
}

export interface PlayerRankingFilters {
  position?: Position;
  teamId?: number;
  name?: string;
  includeProvisional?: boolean;
  page?: number;
  size?: number;
}

export const playerRankingQuery = (seasonId: number, filters: PlayerRankingFilters = {}) =>
  queryOptions({
    queryKey: ['rankings', 'players', seasonId, filters],
    queryFn: ({ signal }) => httpGet<PlayerRanking>('/rankings', { seasonId, ...filters }, signal),
    placeholderData: keepPreviousData,
  });

export const teamRankingQuery = (seasonId: number) =>
  queryOptions({
    queryKey: ['rankings', 'teams', seasonId],
    queryFn: ({ signal }) => httpGet<TeamRanking>('/rankings/teams', { seasonId }, signal),
  });

export const playerRatingQuery = (playerId: number, seasonId: number) =>
  queryOptions({
    queryKey: ['players', playerId, 'rating', seasonId],
    queryFn: ({ signal }) =>
      httpGet<PlayerRating>(`/players/${playerId}/rating`, { seasonId }, signal),
  });

/** Rating na temporada escolhida ou, se o jogador não foi avaliado nela, o mais recente. */
export const preferredRatingQuery = (playerId: number, seasonId: number) =>
  queryOptions({
    queryKey: ['players', playerId, 'rating', 'preferred', seasonId],
    queryFn: async ({ signal }) => {
      const url = `/players/${playerId}/rating`;
      try {
        return await httpGet<PlayerRating>(url, { seasonId }, signal);
      } catch (error) {
        if (error instanceof ApiError && error.status === 404) {
          return httpGet<PlayerRating>(url, {}, signal);
        }
        throw error;
      }
    },
  });

export const competitionCoverageQuery = (seasonId: number) =>
  queryOptions({
    queryKey: ['rankings', 'competitions', seasonId],
    queryFn: ({ signal }) =>
      httpGet<CompetitionCoverage[]>('/rankings/competitions', { seasonId }, signal),
  });

export const ratingHistoryQuery = (playerId: number) =>
  queryOptions({
    queryKey: ['players', playerId, 'rating', 'history'],
    queryFn: ({ signal }) =>
      httpGet<RatingHistoryEntry[]>(`/players/${playerId}/rating/history`, {}, signal),
  });
