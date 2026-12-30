import { useQuery } from '@tanstack/react-query';
import { seasonTeamsQuery } from '@/features/season/api';
import { useSeason } from '@/features/season/SeasonContext';
import { isPosition, POSITION_LABELS, POSITIONS } from '@/shared/lib/position';
import { useDebouncedCallback } from '@/shared/lib/useDebouncedCallback';
import { Field } from '@/shared/ui/Field';
import type { PlayerRankingFilters } from './api';
import styles from './RankingFilters.module.css';

interface RankingFiltersProps {
  filters: PlayerRankingFilters;
  onChange: (changes: PlayerRankingFilters) => void;
}

export function RankingFilters({ filters, onChange }: RankingFiltersProps) {
  const { season } = useSeason();
  const teams = useQuery(seasonTeamsQuery(season.id));
  const searchByName = useDebouncedCallback((name: string) => onChange({ name: name.trim() }));

  return (
    <div className={styles.filters}>
      <Field label="Nome">
        <input
          type="search"
          placeholder="Buscar jogador"
          defaultValue={filters.name}
          onChange={(event) => searchByName(event.target.value)}
        />
      </Field>
      <Field label="Posição">
        <select
          value={filters.position ?? ''}
          onChange={({ target }) =>
            onChange({ position: isPosition(target.value) ? target.value : undefined })
          }
        >
          <option value="">Todas</option>
          {POSITIONS.map((position) => (
            <option key={position} value={position}>
              {POSITION_LABELS[position]}
            </option>
          ))}
        </select>
      </Field>
      <Field label="Time">
        <select
          value={filters.teamId ?? ''}
          onChange={({ target }) => onChange({ teamId: Number(target.value) || undefined })}
        >
          <option value="">Todos</option>
          {teams.data?.map(({ id, name }) => (
            <option key={id} value={id}>
              {name}
            </option>
          ))}
        </select>
      </Field>
      <label className={styles.checkbox}>
        <input
          type="checkbox"
          checked={filters.includeProvisional ?? false}
          onChange={({ target }) => onChange({ includeProvisional: target.checked })}
        />
        Incluir ratings provisórios
      </label>
    </div>
  );
}
