import { useQuery } from '@tanstack/react-query';
import { formatDecimal, formatInteger } from '@/shared/lib/format';
import { Card } from '@/shared/ui/Card';
import { QueryView } from '@/shared/ui/QueryView';
import { Table } from '@/shared/ui/Table';
import { TeamLabel } from '@/shared/ui/TeamLabel';
import { seasonStatisticsQuery, type SeasonStatistics, type StatLine } from './api';

const COLUMNS: { label: string; field: keyof StatLine }[] = [
  { label: 'Minutos', field: 'minutes' },
  { label: 'Gols', field: 'goals' },
  { label: 'Assistências', field: 'assists' },
  { label: 'Finalizações', field: 'shots' },
  { label: 'Passes decisivos', field: 'keyPasses' },
  { label: 'Desarmes', field: 'tackles' },
  { label: 'Interceptações', field: 'interceptions' },
  { label: 'Dribles certos', field: 'dribblesCompleted' },
  { label: 'Defesas', field: 'saves' },
  { label: 'Gols sofridos', field: 'goalsConceded' },
  { label: 'Amarelos', field: 'yellowCards' },
  { label: 'Vermelhos', field: 'redCards' },
];

/** Colunas que não se aplicam ao jogador (por exemplo, defesas de um atacante) são omitidas. */
function columnsWithData(rows: SeasonStatistics[]) {
  return COLUMNS.filter(({ field }) => rows.some(({ stats }) => stats[field] !== null));
}

interface SeasonStatisticsCardProps {
  playerId: number;
  seasonId: number;
}

export function SeasonStatisticsCard({ playerId, seasonId }: SeasonStatisticsCardProps) {
  const statistics = useQuery(seasonStatisticsQuery(playerId, seasonId));
  return (
    <Card title="Números da temporada">
      <QueryView query={statistics}>
        {(rows) => {
          const columns = columnsWithData(rows);
          return (
            <Table caption="Números da temporada por time e competição">
              <thead>
                <tr>
                  <th>Time</th>
                  <th>Competição</th>
                  <th data-numeric>Jogos</th>
                  {columns.map(({ label }) => (
                    <th key={label} data-numeric>
                      {label}
                    </th>
                  ))}
                  <th data-numeric>Nota da fonte</th>
                </tr>
              </thead>
              <tbody>
                {rows.map(({ competition, team, appearances, stats }) => (
                  <tr key={`${competition}-${team.id}`}>
                    <th scope="row">
                      <TeamLabel team={team} />
                    </th>
                    <td>{competition}</td>
                    <td data-numeric>{appearances}</td>
                    {columns.map(({ label, field }) => {
                      const value = stats[field];
                      return (
                        <td key={label} data-numeric>
                          {value === null ? '–' : formatInteger(value)}
                        </td>
                      );
                    })}
                    <td data-numeric>
                      {stats.sourceRating === null ? '–' : formatDecimal(stats.sourceRating)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          );
        }}
      </QueryView>
    </Card>
  );
}
