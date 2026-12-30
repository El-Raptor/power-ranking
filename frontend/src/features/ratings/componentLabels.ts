import { formatDecimal, formatPercent, formatRating } from '@/shared/lib/format';

const LABELS: Record<string, string> = {
  ATTRIBUTE: 'Atributos',
  PERFORMANCE: 'Desempenho',
  CONTEXT: 'Contexto',

  ATTACKING: 'Ataque',
  TECHNICAL: 'Técnica',
  TACTICAL: 'Tática',
  DEFENDING: 'Defesa',
  CREATIVITY: 'Criatividade',
  SHOT_STOPPING: 'Defesas de chutes',
  DISTRIBUTION: 'Distribuição',
  DOMINANCE: 'Domínio de área',

  GOALS_PER_90: 'Gols por 90 min',
  ASSISTS_PER_90: 'Assistências por 90 min',
  SHOTS_PER_90: 'Finalizações por 90 min',
  SHOTS_ON_TARGET_PER_90: 'Finalizações no alvo por 90 min',
  SHOT_ACCURACY: 'Precisão das finalizações',
  PASSES_PER_90: 'Passes por 90 min',
  KEY_PASSES_PER_90: 'Passes decisivos por 90 min',
  TACKLES_PER_90: 'Desarmes por 90 min',
  BLOCKS_PER_90: 'Bloqueios por 90 min',
  INTERCEPTIONS_PER_90: 'Interceptações por 90 min',
  DUELS_WON_PER_90: 'Duelos ganhos por 90 min',
  DUEL_SUCCESS: 'Aproveitamento em duelos',
  DRIBBLES_COMPLETED_PER_90: 'Dribles certos por 90 min',
  DRIBBLE_SUCCESS: 'Aproveitamento em dribles',
  FOULS_DRAWN_PER_90: 'Faltas sofridas por 90 min',
  FOULS_COMMITTED_PER_90: 'Faltas cometidas por 90 min',
  CARDS_PER_90: 'Cartões por 90 min',
  SAVES_PER_90: 'Defesas por 90 min',
  SAVE_RATE: 'Chutes defendidos',
  GOALS_CONCEDED_PER_90: 'Gols sofridos por 90 min',
  MATCH_RATING: 'Nota média nas partidas',
};

const SHARES = new Set([
  'CONTEXT',
  'SHOT_ACCURACY',
  'DUEL_SUCCESS',
  'DRIBBLE_SUCCESS',
  'SAVE_RATE',
]);

/** Itens novos da fórmula aparecem com o próprio código até ganharem um rótulo aqui. */
export const componentLabel = (name: string) => LABELS[name] ?? name;

export function formatRawValue(name: string, value: number | null): string {
  if (value === null) {
    return '–';
  }
  if (SHARES.has(name)) {
    return formatPercent(value);
  }
  return name === 'PERFORMANCE' ? formatRating(value) : formatDecimal(value);
}
