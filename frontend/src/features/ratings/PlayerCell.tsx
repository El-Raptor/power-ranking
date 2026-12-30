import { Link } from 'react-router';
import type { Player, Team } from '@/shared/api/types';
import { Avatar } from '@/shared/ui/Avatar';
import { Badge } from '@/shared/ui/Badge';
import { TeamLabel } from '@/shared/ui/TeamLabel';
import styles from './PlayerCell.module.css';

interface PlayerCellProps {
  player: Player;
  team?: Team;
  provisional?: boolean;
}

export function PlayerCell({ player, team, provisional = false }: PlayerCellProps) {
  return (
    <span className={styles.cell}>
      <Avatar name={player.name} imageUrl={player.photoUrl} />
      <span className={styles.text}>
        <Link to={`/jogadores/${player.id}`}>{player.name}</Link>
        {team && (
          <span className={styles.team}>
            <TeamLabel team={team} />
          </span>
        )}
      </span>
      {provisional && <Badge title="Poucos minutos jogados na temporada">Provisório</Badge>}
    </span>
  );
}
