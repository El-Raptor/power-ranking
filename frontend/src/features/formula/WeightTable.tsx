import { componentLabel } from '@/features/ratings/componentLabels';
import { formatPercent } from '@/shared/lib/format';
import { Table } from '@/shared/ui/Table';

interface WeightTableProps {
  caption: string;
  /** Pesos de cada coluna, na unidade livre usada pela fórmula. */
  columns: Record<string, Record<string, number>>;
}

/** Mostra os pesos como participação no total da coluna, que é como a fórmula os aplica. */
export function WeightTable({ caption, columns }: WeightTableProps) {
  const entries = Object.entries(columns);
  const rows = [...new Set(entries.flatMap(([, weights]) => Object.keys(weights)))];
  return (
    <Table caption={caption}>
      <thead>
        <tr>
          <th>Item</th>
          {entries.map(([name]) => (
            <th key={name} data-numeric>
              {name}
            </th>
          ))}
        </tr>
      </thead>
      <tbody>
        {rows.map((row) => (
          <tr key={row}>
            <th scope="row">{componentLabel(row)}</th>
            {entries.map(([name, weights]) => {
              const total = Object.values(weights).reduce((sum, weight) => sum + weight, 0);
              const weight = weights[row];
              return (
                <td key={name} data-numeric>
                  {weight === undefined ? '–' : formatPercent(weight / total)}
                </td>
              );
            })}
          </tr>
        ))}
      </tbody>
    </Table>
  );
}
