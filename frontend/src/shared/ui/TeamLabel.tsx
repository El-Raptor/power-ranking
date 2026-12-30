import type { Team } from '@/shared/api/types';
import { Avatar } from './Avatar';
import styles from './TeamLabel.module.css';

/** Nome do time com o escudo ao lado, para usar dentro de um texto. */
export function TeamLabel({ team }: { team: Team }) {
  return (
    <span className={styles.label}>
      <Avatar name={team.name} imageUrl={team.logoUrl} size="inline" shape="crest" />
      {team.name}
    </span>
  );
}
