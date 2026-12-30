import { cx } from '@/shared/lib/cx';
import { formatRating } from '@/shared/lib/format';
import styles from './ScoreBar.module.css';

interface ScoreBarProps {
  value: number;
  max?: number;
  series?: 1 | 2;
}

/** Barra de 0 a `max` com o valor escrito ao lado; o texto dispensa a leitura da barra. */
export function ScoreBar({ value, max = 100, series = 1 }: ScoreBarProps) {
  const share = Math.min(Math.max(value / max, 0), 1) * 100;
  return (
    <span className={cx(styles.bar, series === 2 && styles.second)}>
      <span className={styles.track} aria-hidden="true">
        <span className={styles.fill} style={{ width: `${share}%` }} />
      </span>
      <span className={styles.value}>{formatRating(value)}</span>
    </span>
  );
}
