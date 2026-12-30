import { Link } from 'react-router';
import { formatDateTime } from '@/shared/lib/format';
import { Badge } from '@/shared/ui/Badge';
import type { RunInfo } from './api';

export function FormulaNote({ run }: { run: RunInfo }) {
  return (
    <p>
      <Link to="/formula">Fórmula {run.formulaVersion}</Link>, calculado em{' '}
      {formatDateTime(run.calculatedAt)}{' '}
      {run.formulaProvisional && (
        <Badge title="Os pesos ainda não são os definitivos">Pesos provisórios</Badge>
      )}{' '}
      {!run.consolidatedData && (
        <Badge title="Faltam partidas detalhadas: pode haver jogadores ausentes ou no time errado">
          Dados parciais
        </Badge>
      )}
    </p>
  );
}
