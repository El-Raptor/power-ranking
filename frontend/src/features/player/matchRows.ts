import type { MatchStatistics } from './api';

export interface MatchRow {
  id: number;
  title: string;
  kickoffAt: string | null;
  minutes: number;
  goals: number | null;
  assists: number | null;
  rating: number | null;
}

export function toMatchRows(matches: MatchStatistics[]): MatchRow[] {
  return matches.map(({ match, stats }) => ({
    id: match.id,
    title: `${match.homeTeam.name} ${match.homeScore ?? '–'} x ${match.awayScore ?? '–'} ${match.awayTeam.name}`,
    kickoffAt: match.kickoffAt,
    minutes: stats.minutes,
    goals: stats.goals,
    assists: stats.assists,
    rating: stats.sourceRating,
  }));
}
