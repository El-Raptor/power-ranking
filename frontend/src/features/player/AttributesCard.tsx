import type { PlayerRating } from '@/features/ratings/api';
import { componentLabel } from '@/features/ratings/componentLabels';
import { POSITION_LABELS } from '@/shared/lib/position';
import { Card } from '@/shared/ui/Card';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import styles from './AttributesCard.module.css';

export function AttributesCard({ rating }: { rating: PlayerRating }) {
  const attributes = rating.components.find(({ name }) => name === 'ATTRIBUTE')?.children ?? [];
  return (
    <Card
      title="Atributos"
      description={`Calculados a partir das estatísticas, em comparação com outros jogadores da posição (${POSITION_LABELS[rating.position].toLowerCase()}).`}
    >
      <dl className={styles.attributes}>
        {attributes.map(({ name, score }) => (
          <div key={name} className={styles.attribute}>
            <dt>{componentLabel(name)}</dt>
            <dd>
              <ScoreBar value={score} />
            </dd>
          </div>
        ))}
      </dl>
    </Card>
  );
}
