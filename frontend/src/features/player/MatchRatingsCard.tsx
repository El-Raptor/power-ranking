import { useQuery } from '@tanstack/react-query';
import { lazy, Suspense } from 'react';
import { formatDate, formatRating } from '@/shared/lib/format';
import { Card } from '@/shared/ui/Card';
import { EmptyState, Loading } from '@/shared/ui/Feedback';
import { QueryView } from '@/shared/ui/QueryView';
import { Table } from '@/shared/ui/Table';
import { matchStatisticsQuery, type MatchStatistics } from './api';
import { toMatchRows } from './matchRows';
import styles from './MatchRatingsCard.module.css';

const MatchRatingsChart = lazy(() => import('./MatchRatingsChart'));

interface MatchRatingsCardProps {
  playerId: number;
  seasonId: number;
}

export function MatchRatingsCard({ playerId, seasonId }: MatchRatingsCardProps) {
  const matches = useQuery(matchStatisticsQuery(playerId, seasonId));
  return (
    <Card
      title="Nota em cada partida"
      description="Nota de 0 a 10 dada pela fonte dos dados. A média dela é um dos itens do componente Desempenho."
    >
      <QueryView query={matches}>{(data) => <MatchRatings matches={data} />}</QueryView>
    </Card>
  );
}

function MatchRatings({ matches }: { matches: MatchStatistics[] }) {
  const rows = toMatchRows(matches);
  if (rows.length === 0) {
    return (
      <EmptyState title="Nenhuma partida detalhada ainda">
        <p>As partidas são coletadas aos poucos, a cada dia, para respeitar a cota gratuita.</p>
      </EmptyState>
    );
  }
  return (
    <>
      <Suspense fallback={<Loading />}>
        <MatchRatingsChart rows={rows} />
      </Suspense>
      <details className={styles.details}>
        <summary>Ver em tabela</summary>
        <Table caption="Nota em cada partida">
          <thead>
            <tr>
              <th>Data</th>
              <th>Partida</th>
              <th data-numeric>Minutos</th>
              <th data-numeric>Gols</th>
              <th data-numeric>Assistências</th>
              <th data-numeric>Nota</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((row) => (
              <tr key={row.id}>
                <td>{row.kickoffAt ? formatDate(row.kickoffAt) : '–'}</td>
                <th scope="row">{row.title}</th>
                <td data-numeric>{row.minutes}</td>
                <td data-numeric>{row.goals ?? '–'}</td>
                <td data-numeric>{row.assists ?? '–'}</td>
                <td data-numeric>{row.rating === null ? '–' : formatRating(row.rating)}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </details>
    </>
  );
}
