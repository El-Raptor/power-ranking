import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router';
import { CollectionPanel } from '@/features/collection/CollectionPanel';
import { playerRankingQuery, teamRankingQuery } from '@/features/ratings/api';
import { CompetitionCoverageCard } from '@/features/ratings/CompetitionCoverageCard';
import { FormulaNote } from '@/features/ratings/FormulaNote';
import { renderRankingError } from '@/features/ratings/RankingUnavailable';
import { TeamRankingTable } from '@/features/ratings/TeamRankingTable';
import { useSeason } from '@/features/season/SeasonContext';
import { POSITIONS } from '@/shared/lib/position';
import { Card } from '@/shared/ui/Card';
import { PageHeader } from '@/shared/ui/PageHeader';
import { QueryView } from '@/shared/ui/QueryView';
import styles from './DashboardPage.module.css';
import { PositionLeader } from './PositionLeader';
import { TopPlayers } from './TopPlayers';

const TOP_SIZE = 10;

export function DashboardPage() {
  const { competition, season } = useSeason();
  const players = useQuery(playerRankingQuery(season.id, { size: TOP_SIZE }));
  const teams = useQuery(teamRankingQuery(season.id));

  return (
    <>
      <PageHeader title={`${competition.name} ${season.name}`}>
        {players.data && <FormulaNote run={players.data.run} />}
      </PageHeader>
      {players.data && (
        <section className={styles.leaders} aria-label="Líderes por posição">
          {POSITIONS.map((position) => (
            <PositionLeader key={position} position={position} />
          ))}
        </section>
      )}
      <div className={styles.rankings}>
        <Card title="Melhores jogadores" action={<Link to="/jogadores">Ver todos</Link>}>
          <QueryView query={players} renderError={renderRankingError}>
            {(data) => <TopPlayers entries={data.page.items} scale={data.run.scale} />}
          </QueryView>
        </Card>
        <Card title="Melhores times" action={<Link to="/times">Ver todos</Link>}>
          <QueryView query={teams} renderError={renderRankingError}>
            {(data) => (
              <TeamRankingTable entries={data.items.slice(0, TOP_SIZE)} scale={data.run.scale} />
            )}
          </QueryView>
        </Card>
      </div>
      {competition.type === 'COMBINED' && <CompetitionCoverageCard seasonId={season.id} />}
      <CollectionPanel />
    </>
  );
}
