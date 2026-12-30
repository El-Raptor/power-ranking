import type { PlayerRankingEntry } from '@/features/ratings/api';
import { PlayerCell } from '@/features/ratings/PlayerCell';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';

export function TopPlayers({ entries, scale }: { entries: PlayerRankingEntry[]; scale: number }) {
  return (
    <Table caption="Melhores jogadores da temporada">
      <thead>
        <tr>
          <th data-numeric>#</th>
          <th>Jogador</th>
          <th>Power Rating</th>
        </tr>
      </thead>
      <tbody>
        {entries.map(({ rank, player, team, rating }) => (
          <tr key={player.id}>
            <td data-numeric>{rank}</td>
            <th scope="row">
              <PlayerCell player={player} team={team} />
            </th>
            <td>
              <ScoreBar value={rating} max={scale} />
            </td>
          </tr>
        ))}
      </tbody>
    </Table>
  );
}
