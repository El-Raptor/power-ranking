import { useQuery } from '@tanstack/react-query';
import { useParams } from 'react-router';
import { preferredRatingQuery } from '@/features/ratings/api';
import { useSeason } from '@/features/season/SeasonContext';
import { ApiError } from '@/shared/api/http';
import { Card } from '@/shared/ui/Card';
import { EmptyState } from '@/shared/ui/Feedback';
import { QueryView } from '@/shared/ui/QueryView';
import { playerQuery } from './api';
import { AttributesCard } from './AttributesCard';
import { MatchRatingsCard } from './MatchRatingsCard';
import { PlayerHeader } from './PlayerHeader';
import { RatingBreakdownCard } from './RatingBreakdownCard';
import { RatingHistoryCard } from './RatingHistoryCard';
import { SeasonStatisticsCard } from './SeasonStatisticsCard';

export function PlayerPage() {
  const playerId = Number(useParams().playerId);
  const { season } = useSeason();
  const player = useQuery(playerQuery(playerId));
  const rating = useQuery(preferredRatingQuery(playerId, season.id));

  return (
    <QueryView query={player}>
      {(playerData) => (
        <>
          <PlayerHeader player={playerData} rating={rating.data} />
          <QueryView query={rating} renderError={renderUnrated}>
            {(ratingData) => (
              <>
                <RatingBreakdownCard rating={ratingData} />
                <AttributesCard rating={ratingData} />
                <SeasonStatisticsCard playerId={playerId} seasonId={ratingData.season.id} />
                <MatchRatingsCard playerId={playerId} seasonId={ratingData.season.id} />
                <RatingHistoryCard playerId={playerId} />
              </>
            )}
          </QueryView>
        </>
      )}
    </QueryView>
  );
}

function renderUnrated(error: Error) {
  return error instanceof ApiError && error.status === 404 ? (
    <Card>
      <EmptyState title="Jogador sem rating">
        <p>São necessários ao menos 90 minutos em campo na temporada.</p>
      </EmptyState>
    </Card>
  ) : null;
}
