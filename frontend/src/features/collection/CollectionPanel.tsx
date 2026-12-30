import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { useEffect, useRef } from 'react';
import { formatDateTime, formatInteger } from '@/shared/lib/format';
import { Button } from '@/shared/ui/Button';
import { Card } from '@/shared/ui/Card';
import { QueryView } from '@/shared/ui/QueryView';
import { Table } from '@/shared/ui/Table';
import {
  collectionQuery,
  startCollection,
  type CollectionResource,
  type CollectionTarget,
} from './api';

function progressOf(
  { resources }: CollectionTarget,
  resource: CollectionResource,
  total: number,
): string {
  const collected = resources.find((summary) => summary.resource === resource)?.collected ?? 0;
  return total === 0 ? '–' : `${formatInteger(collected)} de ${formatInteger(total)}`;
}

function lastCollectionOf({ resources, availability }: CollectionTarget): string {
  const dates = resources.flatMap(({ lastCollectedAt }) => lastCollectedAt ?? []).sort();
  const latest = dates.at(-1);
  if (latest) {
    return formatDateTime(latest);
  }
  return availability === 'AVAILABLE' ? 'Aguardando coleta' : 'Fonte sem chave configurada';
}

/** Fora do plano e sem dados: a linha ficaria sempre vazia, então vira um aviso abaixo da tabela. */
function isOutOfReach({ availability, teams }: CollectionTarget): boolean {
  return availability === 'SEASON_NOT_COVERED' && teams === 0;
}

function describeOutOfReach(targets: CollectionTarget[]): string {
  const years = [...new Set(targets.map(({ year }) => year))].sort();
  const noun = targets.length === 1 ? 'temporada' : 'temporadas';
  return `Fora do plano atual da fonte: ${formatInteger(targets.length)} ${noun} de ${new Intl.ListFormat('pt-BR').format(years.map(String))}. A coleta começa quando o plano incluir esses anos.`;
}

/** Durante a coleta os rankings podem ser recalculados; ao terminar, qualquer dado pode ter mudado. */
function useRefreshDuringCollection(running: boolean | undefined, checkedAt: number) {
  const queryClient = useQueryClient();
  const wasRunning = useRef(false);
  useEffect(() => {
    if (running) {
      void queryClient.invalidateQueries({ queryKey: ['rankings'] });
    } else if (wasRunning.current) {
      void queryClient.invalidateQueries();
    }
    wasRunning.current = running ?? false;
  }, [running, checkedAt, queryClient]);
}

export function CollectionPanel() {
  const queryClient = useQueryClient();
  const overview = useQuery(collectionQuery());
  const start = useMutation({
    mutationFn: startCollection,
    onSettled: () => queryClient.invalidateQueries({ queryKey: collectionQuery().queryKey }),
  });
  const running = overview.data?.running;
  useRefreshDuringCollection(running, overview.dataUpdatedAt);

  return (
    <Card
      title="Coleta de dados"
      description={
        running
          ? 'Coleta em andamento, no ritmo permitido pelo plano da fonte.'
          : 'Busca somente o que ainda falta, dentro da cota diária da fonte.'
      }
      action={
        <Button disabled={running !== false || start.isPending} onClick={() => start.mutate()}>
          {running ? 'Coletando…' : 'Coletar pendentes'}
        </Button>
      }
    >
      {start.error && <p role="alert">{start.error.message}</p>}
      <QueryView query={overview}>
        {({ targets }) => {
          const outOfReach = targets.filter(isOutOfReach);
          return (
            <>
              <Table caption="Situação da coleta por competição">
                <thead>
                  <tr>
                    <th>Competição</th>
                    <th data-numeric>Elencos</th>
                    <th data-numeric>Partidas</th>
                    <th data-numeric data-secondary>
                      Falhas
                    </th>
                    <th data-secondary>Última coleta</th>
                  </tr>
                </thead>
                <tbody>
                  {targets
                    .filter((target) => !isOutOfReach(target))
                    .map((target) => (
                      <tr key={`${target.source}-${target.name}-${target.year}`}>
                        <th scope="row">
                          {target.name} {target.year}
                        </th>
                        <td data-numeric>{progressOf(target, 'PLAYERS', target.teams)}</td>
                        <td data-numeric>
                          {target.matchStatisticsAvailable
                            ? progressOf(target, 'MATCH_STATISTICS', target.finishedMatches)
                            : 'Sem dados na fonte'}
                        </td>
                        <td data-numeric data-secondary>
                          {formatInteger(
                            target.resources.reduce((sum, { failed }) => sum + failed, 0),
                          )}
                        </td>
                        <td data-secondary>{lastCollectionOf(target)}</td>
                      </tr>
                    ))}
                </tbody>
              </Table>
              {outOfReach.length > 0 && <p>{describeOutOfReach(outOfReach)}</p>}
            </>
          );
        }}
      </QueryView>
    </Card>
  );
}
