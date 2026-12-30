import { useQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { playerRankingQuery } from '@/features/ratings/api';
import { PlayerCell } from '@/features/ratings/PlayerCell';
import { useSeason } from '@/features/season/SeasonContext';
import { useDebouncedCallback } from '@/shared/lib/useDebouncedCallback';
import { Button } from '@/shared/ui/Button';
import { Card } from '@/shared/ui/Card';
import { Field } from '@/shared/ui/Field';
import styles from './ComparePage.module.css';
import type { Contender } from './Comparison';

const MAX_RESULTS = 6;

interface PlayerPickerProps {
  label: string;
  selected: Contender | null;
  onSelect: (playerId: number | null) => void;
}

export function PlayerPicker({ label, selected, onSelect }: PlayerPickerProps) {
  return (
    <Card title={label}>
      {selected ? (
        <div className={styles.selected}>
          <PlayerCell player={selected.player} team={selected.rating?.team} />
          <Button onClick={() => onSelect(null)}>Trocar</Button>
        </div>
      ) : (
        <PlayerSearch onSelect={onSelect} />
      )}
    </Card>
  );
}

function PlayerSearch({ onSelect }: { onSelect: (playerId: number) => void }) {
  const { season } = useSeason();
  const [name, setName] = useState('');
  const search = useDebouncedCallback((text: string) => setName(text.trim()));
  const { data, isError } = useQuery({
    ...playerRankingQuery(season.id, { name, includeProvisional: true, size: MAX_RESULTS }),
    enabled: name !== '',
  });
  const results = name === '' ? undefined : data?.page.items;

  return (
    <>
      <Field label="Nome">
        <input
          type="search"
          placeholder="Digite o nome do jogador"
          onChange={(event) => search(event.target.value)}
        />
      </Field>
      <ul className={styles.results} aria-live="polite">
        {results?.map(({ player, team }) => (
          <li key={player.id}>
            <Button className={styles.option} onClick={() => onSelect(player.id)}>
              {player.name} <span>{team.name}</span>
            </Button>
          </li>
        ))}
      </ul>
      {results?.length === 0 && <p className={styles.hint}>Nenhum jogador encontrado.</p>}
      {isError && <p className={styles.hint}>A temporada escolhida ainda não tem ranking.</p>}
    </>
  );
}
