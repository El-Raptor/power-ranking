import { queryOptions } from '@tanstack/react-query';
import { httpGet, httpPost } from '@/shared/api/http';

export type CollectionResource =
  'COMPETITION' | 'TEAMS' | 'MATCHES' | 'PLAYERS' | 'MATCH_STATISTICS';

export interface CollectionSummary {
  resource: CollectionResource;
  collected: number;
  failed: number;
  lastCollectedAt: string | null;
  nextCollectionAt: string | null;
}

export type TargetAvailability = 'AVAILABLE' | 'SOURCE_DISABLED' | 'SEASON_NOT_COVERED';

export interface CollectionTarget {
  source: 'DEMO' | 'API_FOOTBALL';
  name: string;
  year: number;
  availability: TargetAvailability;
  /** Zero enquanto a lista de times não foi coletada. */
  teams: number;
  /** Zero enquanto o calendário não foi coletado. */
  finishedMatches: number;
  matchStatisticsAvailable: boolean;
  resources: CollectionSummary[];
}

export interface CollectionOverview {
  running: boolean;
  targets: CollectionTarget[];
}

const POLLING_MS = 10_000;

export const collectionQuery = () =>
  queryOptions({
    queryKey: ['collections'],
    queryFn: ({ signal }) => httpGet<CollectionOverview>('/collections', {}, signal),
    refetchInterval: ({ state }) => (state.data?.running ? POLLING_MS : false),
  });

export const startCollection = () => httpPost('/collections');
