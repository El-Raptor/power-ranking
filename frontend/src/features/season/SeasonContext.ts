import { createContext, useContext } from 'react';
import type { Competition, Season } from './api';

export interface SeasonSelection {
  competitions: Competition[];
  seasons: Season[];
  competition: Competition;
  season: Season;
  selectCompetition: (id: number) => void;
  selectSeason: (id: number) => void;
}

export const SeasonContext = createContext<SeasonSelection | null>(null);

export function useSeason(): SeasonSelection {
  const selection = useContext(SeasonContext);
  if (!selection) {
    throw new Error('useSeason deve ser usado dentro de SeasonProvider');
  }
  return selection;
}
