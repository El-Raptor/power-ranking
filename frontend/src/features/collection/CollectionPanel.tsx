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

function lastCollectionOf({ resources, enabled }: CollectionTarget): string {
  const dates = resources.flatMap(({ lastCollectedAt }) => lastCollectedAt ?? []).sort();
  const latest = dates.at(-1);
  if (latest) {
    return formatDateTime(latest);
  }
  return enabled ? 'Aguardando coleta' : 'Fonte sem chave configurada';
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
          ? 'Coleta em andamento. O limite do plano gratuito é de 10 requisições por minuto.'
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
        {({ targets }) => (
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
              {targets.map((target) => (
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
                    {formatInteger(target.resources.reduce((sum, { failed }) => sum + failed, 0))}
                  </td>
                  <td data-secondary>{lastCollectionOf(target)}</td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </QueryView>
    </Card>
  );
}
