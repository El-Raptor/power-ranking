import { useQuery } from '@tanstack/react-query';
import { ratingHistoryQuery } from '@/features/ratings/api';
import { formatDateTime } from '@/shared/lib/format';
import { Card } from '@/shared/ui/Card';
import { QueryView } from '@/shared/ui/QueryView';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';
import { TeamLabel } from '@/shared/ui/TeamLabel';

export function RatingHistoryCard({ playerId }: { playerId: number }) {
  const history = useQuery(ratingHistoryQuery(playerId));
  return (
    <Card
      title="Histórico do rating"
      description="Um registro por cálculo. Mudar a fórmula cria novos registros sem apagar os antigos."
    >
      <QueryView query={history}>
        {(entries) => (
          <Table caption="Histórico do rating">
            <thead>
              <tr>
                <th>Temporada</th>
                <th>Time</th>
                <th>Fórmula</th>
                <th>Calculado em</th>
                <th>Power Rating</th>
              </tr>
            </thead>
            <tbody>
              {entries.map(({ run, season, team, rating }) => (
                <tr key={`${season.id}-${run.calculatedAt}`}>
                  <th scope="row">
                    {season.competition} {season.year}
                  </th>
                  <td>
                    <TeamLabel team={team} />
                  </td>
                  <td>{run.formulaVersion}</td>
                  <td>{formatDateTime(run.calculatedAt)}</td>
                  <td>
                    <ScoreBar value={rating} max={run.scale} />
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </QueryView>
    </Card>
  );
}
