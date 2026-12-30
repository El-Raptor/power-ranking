import type { PlayerRating, RatingComponent } from '@/features/ratings/api';
import { componentLabel } from '@/features/ratings/componentLabels';
import type { Player } from '@/shared/api/types';
import { POSITION_LABELS } from '@/shared/lib/position';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';
import styles from './ComparePage.module.css';
import { compareRatings, type ComparisonRow } from './compareRatings';

export interface Contender {
  player: Player;
  rating: PlayerRating | null;
}

export function Comparison({ first, second }: { first: Contender; second: Contender }) {
  const rows = compareRatings(first.rating, second.rating);
  return (
    <>
      <div className={styles.legend}>
        {[first, second].map(({ player, rating }) => (
          <span key={player.id} className={styles.key}>
            {player.name}
            {rating && ` (${POSITION_LABELS[rating.position].toLowerCase()})`}
          </span>
        ))}
      </div>
      <Table caption={`Comparação entre ${first.player.name} e ${second.player.name}`}>
        <thead>
          <tr>
            <th>Item</th>
            <th>Pontuação</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <ComparisonTableRow key={row.name} row={row} />
          ))}
        </tbody>
      </Table>
    </>
  );
}

function ComparisonTableRow({ row }: { row: ComparisonRow }) {
  return (
    <tr>
      <th scope="row">{row.name === 'POWER_RATING' ? 'Power Rating' : componentLabel(row.name)}</th>
      <td>
        <span className={styles.pair}>
          <ScoreOrMissing value={row.first} max={row.max} series={1} />
          <ScoreOrMissing value={row.second} max={row.max} series={2} />
        </span>
      </td>
    </tr>
  );
}

interface ScoreOrMissingProps {
  value: RatingComponent['score'] | null;
  max: number;
  series: 1 | 2;
}

function ScoreOrMissing({ value, max, series }: ScoreOrMissingProps) {
  return value === null ? (
    <span className={styles.missing}>Não se aplica</span>
  ) : (
    <ScoreBar value={value} max={max} series={series} />
  );
}
