import { Link } from 'react-router';
import type { PlayerRating } from '@/features/ratings/api';
import { FormulaNote } from '@/features/ratings/FormulaNote';
import type { Player } from '@/shared/api/types';
import { ageFrom, formatInteger, formatRating } from '@/shared/lib/format';
import { POSITION_LABELS } from '@/shared/lib/position';
import { Avatar } from '@/shared/ui/Avatar';
import { Badge } from '@/shared/ui/Badge';
import { TeamLabel } from '@/shared/ui/TeamLabel';
import styles from './PlayerHeader.module.css';

interface PlayerHeaderProps {
  player: Player;
  rating: PlayerRating | undefined;
}

export function PlayerHeader({ player, rating }: PlayerHeaderProps) {
  const position = rating?.position ?? player.position;
  const details = [
    position && POSITION_LABELS[position],
    player.birthDate && `${ageFrom(player.birthDate)} anos`,
    player.heightCm && `${player.heightCm} cm`,
    player.country,
  ].filter(Boolean);

  return (
    <header className={styles.header}>
      <Avatar name={player.name} imageUrl={player.photoUrl} size="large" />
      <div className={styles.identity}>
        <h1>{player.name}</h1>
        {rating && <TeamLabel team={rating.team} />}
        <p>{details.join(', ')}</p>
        {rating && <FormulaNote run={rating.run} />}
        <Link to={`/comparar?a=${player.id}`}>Comparar com outro jogador</Link>
      </div>
      {rating && (
        <div className={styles.rating}>
          <span className={styles.value}>{formatRating(rating.rating)}</span>
          <span>Power Rating, de 0 a {formatInteger(rating.run.scale)}</span>
          {rating.provisional && (
            <Badge title="Poucos minutos jogados na temporada">Rating provisório</Badge>
          )}
        </div>
      )}
    </header>
  );
}
