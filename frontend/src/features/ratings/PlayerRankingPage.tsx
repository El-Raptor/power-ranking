import { useQuery } from '@tanstack/react-query';
import { useSearchParams } from 'react-router';
import { useSeason } from '@/features/season/SeasonContext';
import { formatInteger } from '@/shared/lib/format';
import { isPosition, POSITION_LABELS } from '@/shared/lib/position';
import { Card } from '@/shared/ui/Card';
import { EmptyState } from '@/shared/ui/Feedback';
import { PageHeader } from '@/shared/ui/PageHeader';
import { Pagination } from '@/shared/ui/Pagination';
import { QueryView } from '@/shared/ui/QueryView';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';
import { playerRankingQuery, type PlayerRanking, type PlayerRankingFilters } from './api';
import { FormulaNote } from './FormulaNote';
import { PlayerCell } from './PlayerCell';
import { RankingFilters } from './RankingFilters';
import { renderRankingError } from './RankingUnavailable';

const PAGE_SIZE = 25;

function readFilters(params: URLSearchParams): PlayerRankingFilters {
  const position = params.get('posicao');
  return {
    position: isPosition(position) ? position : undefined,
    teamId: Number(params.get('time')) || undefined,
    name: params.get('nome') ?? undefined,
    includeProvisional: params.get('provisorios') === 'sim',
    page: Math.max((Number(params.get('pagina')) || 1) - 1, 0),
    size: PAGE_SIZE,
  };
}

function writeFilters(filters: PlayerRankingFilters): Record<string, string> {
  return {
    ...(filters.position && { posicao: filters.position }),
    ...(filters.teamId && { time: String(filters.teamId) }),
    ...(filters.name && { nome: filters.name }),
    ...(filters.includeProvisional && { provisorios: 'sim' }),
    ...(filters.page && { pagina: String(filters.page + 1) }),
  };
}

/** Os filtros ficam na URL: a página pode ser recarregada, compartilhada e navegada com "voltar". */
export function PlayerRankingPage() {
  const { season } = useSeason();
  const [params, setParams] = useSearchParams();
  const filters = readFilters(params);
  const ranking = useQuery(playerRankingQuery(season.id, filters));

  const updateFilters = (changes: PlayerRankingFilters) =>
    setParams(writeFilters({ ...filters, page: 0, ...changes }));

  return (
    <>
      <PageHeader title="Ranking de jogadores">
        {ranking.data && <FormulaNote run={ranking.data.run} />}
      </PageHeader>
      <Card>
        <RankingFilters filters={filters} onChange={updateFilters} />
        <QueryView query={ranking} renderError={renderRankingError}>
          {(data) => (
            <PlayerRankingTable ranking={data} onPageChange={(page) => updateFilters({ page })} />
          )}
        </QueryView>
      </Card>
    </>
  );
}

interface PlayerRankingTableProps {
  ranking: PlayerRanking;
  onPageChange: (page: number) => void;
}

function PlayerRankingTable({ ranking: { run, page }, onPageChange }: PlayerRankingTableProps) {
  if (page.items.length === 0) {
    return <EmptyState title="Nenhum jogador corresponde aos filtros" />;
  }
  return (
    <>
      <Table caption="Ranking de jogadores">
        <thead>
          <tr>
            <th data-numeric>#</th>
            <th>Jogador</th>
            <th data-secondary>Posição</th>
            <th data-numeric data-secondary>
              Minutos
            </th>
            <th>Power Rating</th>
          </tr>
        </thead>
        <tbody>
          {page.items.map((entry) => (
            <tr key={entry.player.id}>
              <td data-numeric>{entry.rank}</td>
              <th scope="row">
                <PlayerCell
                  player={entry.player}
                  team={entry.team}
                  provisional={entry.provisional}
                />
              </th>
              <td data-secondary>{POSITION_LABELS[entry.position]}</td>
              <td data-numeric data-secondary>
                {formatInteger(entry.minutes)}
              </td>
              <td>
                <ScoreBar value={entry.rating} max={run.scale} />
              </td>
            </tr>
          ))}
        </tbody>
      </Table>
      <Pagination {...page} onChange={onPageChange} />
    </>
  );
}
