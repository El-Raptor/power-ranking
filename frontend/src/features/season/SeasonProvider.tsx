import { useQuery } from '@tanstack/react-query';
import { useMemo, useState, type ReactNode } from 'react';
import { EmptyState, ErrorState, Loading } from '@/shared/ui/Feedback';
import { competitionsQuery, seasonsQuery, type Competition } from './api';
import { SeasonContext, type SeasonSelection } from './SeasonContext';

const STORAGE_KEY = 'power-ranking:season';
const RETRY_WHILE_EMPTY_MS = 3000;

interface StoredSelection {
  competitionId?: number;
  seasonId?: number;
}

function readStored(): StoredSelection {
  try {
    return (JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '{}') ?? {}) as StoredSelection;
  } catch {
    return {};
  }
}

/** O ranking geral vem primeiro; sem ele, dados reais têm preferência sobre a demonstração. */
function defaultCompetition(competitions: Competition[]): Competition | undefined {
  return (
    competitions.find(({ type }) => type === 'COMBINED') ??
    competitions.find(({ source }) => source !== 'DEMO') ??
    competitions[0]
  );
}

/** Copas têm poucas partidas por time e não formam um ranking próprio. */
function withOwnRanking(competitions: Competition[]): Competition[] {
  return competitions.filter(({ type }) => type !== 'CUP');
}

export function SeasonProvider({ children }: { children: ReactNode }) {
  const [stored, setStored] = useState(readStored);

  const competitions = useQuery({
    ...competitionsQuery(),
    select: withOwnRanking,
    refetchInterval: ({ state }) => (state.data?.length === 0 ? RETRY_WHILE_EMPTY_MS : false),
  });
  const competition =
    competitions.data?.find(({ id }) => id === stored.competitionId) ??
    defaultCompetition(competitions.data ?? []);

  const seasons = useQuery({
    ...seasonsQuery(competition?.id ?? 0),
    enabled: competition !== undefined,
  });
  const season = seasons.data?.find(({ id }) => id === stored.seasonId) ?? seasons.data?.[0];

  const selection = useMemo<SeasonSelection | null>(() => {
    if (!competition || !season) {
      return null;
    }
    const select = (next: StoredSelection) => {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
      setStored(next);
    };
    return {
      competitions: competitions.data ?? [],
      seasons: seasons.data ?? [],
      competition,
      season,
      selectCompetition: (competitionId) => select({ competitionId }),
      selectSeason: (seasonId) => select({ competitionId: competition.id, seasonId }),
    };
  }, [competitions.data, seasons.data, competition, season]);

  if (selection) {
    return <SeasonContext value={selection}>{children}</SeasonContext>;
  }
  const error = competitions.error ?? seasons.error;
  if (error) {
    return <ErrorState error={error} onRetry={() => void competitions.refetch()} />;
  }
  if (competitions.data?.length === 0) {
    return (
      <EmptyState title="A primeira coleta está começando">
        <p>As competições aparecem aqui em alguns segundos.</p>
      </EmptyState>
    );
  }
  return <Loading />;
}
