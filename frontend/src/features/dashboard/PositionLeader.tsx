import { useQuery } from '@tanstack/react-query';
import { playerRankingQuery } from '@/features/ratings/api';
import { PlayerCell } from '@/features/ratings/PlayerCell';
import { useSeason } from '@/features/season/SeasonContext';
import type { Position } from '@/shared/api/types';
import { formatRating } from '@/shared/lib/format';
import { POSITION_LABELS } from '@/shared/lib/position';
import styles from './PositionLeader.module.css';

export function PositionLeader({ position }: { position: Position }) {
  const { season } = useSeason();
  const { data } = useQuery(playerRankingQuery(season.id, { position, size: 1 }));
  const leader = data?.page.items[0];

  return (
    <article className={styles.leader}>
      <div className={styles.summary}>
        <h2>{POSITION_LABELS[position]}</h2>
        {leader && <span className={styles.rating}>{formatRating(leader.rating)}</span>}
      </div>
      {leader && <PlayerCell player={leader.player} team={leader.team} />}
    </article>
  );
}
