import { useQuery } from '@tanstack/react-query';
import { useSeason } from '@/features/season/SeasonContext';
import { Card } from '@/shared/ui/Card';
import { PageHeader } from '@/shared/ui/PageHeader';
import { QueryView } from '@/shared/ui/QueryView';
import { teamRankingQuery } from './api';
import { FormulaNote } from './FormulaNote';
import { renderRankingError } from './RankingUnavailable';
import { TeamRankingTable } from './TeamRankingTable';

export function TeamRankingPage() {
  const { season } = useSeason();
  const ranking = useQuery(teamRankingQuery(season.id));

  return (
    <>
      <PageHeader title="Ranking de times">
        {ranking.data && <FormulaNote run={ranking.data.run} />}
      </PageHeader>
      <Card description="Média dos ratings do elenco, ponderada pelos minutos de cada jogador no time.">
        <QueryView query={ranking} renderError={renderRankingError}>
          {(data) => <TeamRankingTable entries={data.items} scale={data.run.scale} />}
        </QueryView>
      </Card>
    </>
  );
}
