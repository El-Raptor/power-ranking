import type { ReactElement } from 'react';
import type { PlayerRating, RatingComponent } from '@/features/ratings/api';
import { componentLabel, formatRawValue } from '@/features/ratings/componentLabels';
import { formatInteger, formatPercent, formatRating } from '@/shared/lib/format';
import { Card } from '@/shared/ui/Card';
import { ScoreBar } from '@/shared/ui/ScoreBar';
import { Table } from '@/shared/ui/Table';
import styles from './RatingBreakdownCard.module.css';

function describe({ name, rawValue, score }: RatingComponent, minutes: number): string {
  switch (name) {
    case 'PERFORMANCE':
      return rawValue !== null && rawValue - score > 0.05
        ? `Seria ${formatRating(rawValue)}, reduzido por ter apenas ${formatInteger(minutes)} minutos em campo.`
        : 'Amostra de minutos completa, sem redução.';
    case 'CONTEXT':
      return `O time conquistou ${formatPercent(rawValue ?? 0)} dos pontos que disputou.`;
    default:
      return 'Média dos atributos, com pesos que variam conforme a posição.';
  }
}

function shareOf(component: RatingComponent, siblings: RatingComponent[]): number {
  return component.weight / siblings.reduce((total, { weight }) => total + weight, 0);
}

export function RatingBreakdownCard({ rating }: { rating: PlayerRating }) {
  return (
    <Card
      title="Como o rating foi formado"
      description="Cada estatística vira uma pontuação de 0 a 100: a porcentagem de jogadores da mesma posição que ele supera na temporada."
    >
      <div className={styles.components}>
        {rating.components.map((component) => (
          <section key={component.name} className={styles.component}>
            <h3>{componentLabel(component.name)}</h3>
            <ScoreBar value={component.score} />
            <p>
              Vale {formatPercent(shareOf(component, rating.components))} do rating e soma{' '}
              <strong>{formatRating(component.contribution)} pontos</strong>.{' '}
              {describe(component, rating.minutes)}
            </p>
          </section>
        ))}
      </div>
      <CompetitionAdjustment rating={rating} />
      <details className={styles.details}>
        <summary>Ver todas as estatísticas usadas</summary>
        <Table caption="Estatísticas que formaram o rating">
          <thead>
            <tr>
              <th>Grupo</th>
              <th>Estatística</th>
              <th data-numeric>Valor</th>
              <th data-numeric>Pontuação</th>
              <th data-numeric>Peso no grupo</th>
            </tr>
          </thead>
          <tbody>{rating.components.flatMap(renderGroup)}</tbody>
        </Table>
      </details>
    </Card>
  );
}

function CompetitionAdjustment({ rating }: { rating: PlayerRating }) {
  const { competitionFactor, components, run } = rating;
  if (competitionFactor === 1) {
    return null;
  }
  const points = components.reduce((total, { contribution }) => total + contribution, 0);
  return (
    <p className={styles.adjustment}>
      Os componentes somam {formatRating((points * run.scale) / 100)} pontos. O rating final vale{' '}
      <strong>{formatPercent(competitionFactor)}</strong> disso, que é a força média das competições
      que ele disputou.
    </p>
  );
}

/** Um grupo é o componente cujos filhos já são estatísticas; os demais níveis são percorridos. */
function renderGroup(group: RatingComponent): ReactElement[] {
  return group.children.flatMap((child) =>
    child.children.length > 0
      ? renderGroup(child)
      : [
          <tr key={`${group.name}-${child.name}`}>
            <td>{componentLabel(group.name)}</td>
            <th scope="row">{componentLabel(child.name)}</th>
            <td data-numeric>{formatRawValue(child.name, child.rawValue)}</td>
            <td data-numeric>{formatRating(child.score)}</td>
            <td data-numeric>{formatPercent(shareOf(child, group.children))}</td>
          </tr>,
        ],
  );
}
