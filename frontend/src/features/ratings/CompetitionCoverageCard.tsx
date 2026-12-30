import { useQuery } from '@tanstack/react-query';
import { formatInteger, formatPercent } from '@/shared/lib/format';
import { Card } from '@/shared/ui/Card';
import { QueryView } from '@/shared/ui/QueryView';
import { Table } from '@/shared/ui/Table';
import { competitionCoverageQuery, type CompetitionCoverage } from './api';
import { renderRankingError } from './RankingUnavailable';

function describeStatus({ counted, consolidatedData }: CompetitionCoverage): string {
  if (!counted) {
    return 'Aguardando coleta';
  }
  return consolidatedData ? 'Contada, partida a partida' : 'Contada, com totais da temporada';
}

function describeProgress(coverage: CompetitionCoverage[]): string {
  const counted = coverage.filter((competition) => competition.counted).length;
  return `${formatInteger(counted)} de ${formatInteger(coverage.length)} já contam. As demais entram sozinhas quando a coleta de cada uma terminar.`;
}

/** Mostra o que o ranking geral considera, para que uma liga ainda ausente não pareça um erro. */
export function CompetitionCoverageCard({ seasonId }: { seasonId: number }) {
  const coverage = useQuery(competitionCoverageQuery(seasonId));
  return (
    <Card
      title="Competições do ranking geral"
      description={coverage.data && describeProgress(coverage.data)}
    >
      <QueryView query={coverage} renderError={renderRankingError}>
        {(competitions) => (
          <Table caption="Competições do ranking geral">
            <thead>
              <tr>
                <th>Competição</th>
                <th data-numeric>Força</th>
                <th>Situação</th>
              </tr>
            </thead>
            <tbody>
              {competitions.map((competition) => (
                <tr key={competition.name}>
                  <th scope="row">{competition.name}</th>
                  <td data-numeric>{formatPercent(competition.strength)}</td>
                  <td>{describeStatus(competition)}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </QueryView>
    </Card>
  );
}
