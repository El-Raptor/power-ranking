import { useQueries } from '@tanstack/react-query';
import { useSearchParams } from 'react-router';
import { playerQuery } from '@/features/player/api';
import { playerRatingQuery } from '@/features/ratings/api';
import { useSeason } from '@/features/season/SeasonContext';
import { Card } from '@/shared/ui/Card';
import { EmptyState } from '@/shared/ui/Feedback';
import { PageHeader } from '@/shared/ui/PageHeader';
import styles from './ComparePage.module.css';
import { Comparison, type Contender } from './Comparison';
import { PlayerPicker } from './PlayerPicker';

const SLOTS = ['a', 'b'] as const;

function useContenders(ids: (number | null)[], seasonId: number): (Contender | null)[] {
  const players = useQueries({
    queries: ids.map((id) => ({ ...playerQuery(id ?? 0), enabled: id !== null })),
  });
  const ratings = useQueries({
    queries: ids.map((id) => ({ ...playerRatingQuery(id ?? 0, seasonId), enabled: id !== null })),
  });
  return ids.map((_, index) => {
    const player = players[index]?.data;
    return player ? { player, rating: ratings[index]?.data ?? null } : null;
  });
}

export function ComparePage() {
  const { season } = useSeason();
  const [params, setParams] = useSearchParams();
  const ids = SLOTS.map((slot) => Number(params.get(slot)) || null);
  const [first = null, second = null] = useContenders(ids, season.id);

  const select = (slot: string, playerId: number | null) =>
    setParams((current) => {
      const next = new URLSearchParams(current);
      if (playerId === null) {
        next.delete(slot);
      } else {
        next.set(slot, String(playerId));
      }
      return next;
    });

  return (
    <>
      <PageHeader title="Comparar jogadores">
        <p>
          Os atributos são relativos à posição de cada um. A comparação é mais justa entre jogadores
          da mesma posição.
        </p>
      </PageHeader>
      <div className={styles.pickers}>
        <PlayerPicker
          label="Primeiro jogador"
          selected={first}
          onSelect={(id) => select('a', id)}
        />
        <PlayerPicker
          label="Segundo jogador"
          selected={second}
          onSelect={(id) => select('b', id)}
        />
      </div>
      <Card>
        {first && second ? (
          <Comparison first={first} second={second} />
        ) : (
          <EmptyState title="Escolha dois jogadores para comparar" />
        )}
      </Card>
    </>
  );
}
