import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
  type TooltipContentProps,
} from 'recharts';
import { formatDate, formatRating } from '@/shared/lib/format';
import type { MatchRow } from './matchRows';
import styles from './MatchRatingsCard.module.css';

const AXIS_TEXT = { fill: 'var(--ink-muted)', fontSize: 13 };

const MAX_RATING = 10;

/** Marcas inteiras, da menor nota até 10; o eixo começa em 5 ou menos para não exagerar oscilações. */
function ticksOf(rows: MatchRow[]): number[] {
  const ratings = rows.flatMap(({ rating }) => (rating === null ? [] : [rating]));
  const start = Math.min(5, Math.floor(Math.min(...ratings)));
  return Array.from({ length: MAX_RATING - start + 1 }, (_, index) => start + index);
}

function MatchTooltip({ active, payload }: Partial<TooltipContentProps>) {
  const row = payload?.[0]?.payload as MatchRow | undefined;
  if (!active || !row || row.rating === null) {
    return null;
  }
  return (
    <div className={styles.tooltip}>
      <strong>{formatRating(row.rating)}</strong>
      <div>{row.title}</div>
      <div>
        {row.kickoffAt && `${formatDate(row.kickoffAt)}, `}
        {row.minutes} minutos
      </div>
    </div>
  );
}

export default function MatchRatingsChart({ rows }: { rows: MatchRow[] }) {
  const ticks = ticksOf(rows);
  return (
    <ResponsiveContainer width="100%" height={240}>
      <LineChart data={rows} margin={{ top: 8, right: 12, bottom: 0, left: -24 }}>
        <CartesianGrid vertical={false} stroke="var(--line)" />
        <XAxis
          dataKey="kickoffAt"
          tickFormatter={(value: string | null) => (value ? formatDate(value).slice(0, 5) : '')}
          tick={AXIS_TEXT}
          tickLine={false}
          axisLine={{ stroke: 'var(--line)' }}
          minTickGap={32}
        />
        <YAxis
          domain={[ticks[0] ?? 0, MAX_RATING]}
          ticks={ticks}
          interval={0}
          tick={AXIS_TEXT}
          tickLine={false}
          axisLine={false}
        />
        <Tooltip
          content={<MatchTooltip />}
          cursor={{ stroke: 'var(--ink-muted)', strokeWidth: 1 }}
        />
        <Line
          dataKey="rating"
          stroke="var(--series-1)"
          strokeWidth={2}
          dot={{ r: 4, fill: 'var(--series-1)', stroke: 'var(--surface)', strokeWidth: 2 }}
          activeDot={{ r: 6, fill: 'var(--series-1)', stroke: 'var(--surface)', strokeWidth: 2 }}
          isAnimationActive={false}
        />
      </LineChart>
    </ResponsiveContainer>
  );
}
