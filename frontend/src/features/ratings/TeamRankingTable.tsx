import { Link } from 'react-router';
import { Avatar } from '@/shared/ui/Avatar';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';
import type { TeamRankingEntry } from './api';
import styles from './PlayerCell.module.css';

interface TeamRankingTableProps {
  entries: TeamRankingEntry[];
  scale: number;
}

export function TeamRankingTable({ entries, scale }: TeamRankingTableProps) {
  return (
    <Table caption="Ranking de times">
      <thead>
        <tr>
          <th data-numeric>#</th>
          <th>Time</th>
          <th data-numeric data-secondary>
            Avaliados
          </th>
          <th>Power Rating</th>
        </tr>
      </thead>
      <tbody>
        {entries.map(({ rank, team, rating, ratedPlayers }) => (
          <tr key={team.id}>
            <td data-numeric>{rank}</td>
            <th scope="row">
              <span className={styles.cell}>
                <Avatar name={team.name} imageUrl={team.logoUrl} shape="crest" />
                <span className={styles.text}>
                  <Link to={`/jogadores?time=${team.id}`}>{team.name}</Link>
                </span>
              </span>
            </th>
            <td data-numeric data-secondary>
              {ratedPlayers}
            </td>
            <td>
              <ScoreBar value={rating} max={scale} />
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}
