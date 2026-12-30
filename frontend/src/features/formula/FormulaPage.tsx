import { useQuery } from '@tanstack/react-query';
import { componentLabel } from '@/features/ratings/componentLabels';
import { formatDateTime, formatInteger, formatPercent } from '@/shared/lib/format';
import { POSITION_LABELS, POSITIONS } from '@/shared/lib/position';
import { Badge } from '@/shared/ui/Badge';
import { Card } from '@/shared/ui/Card';
import { EmptyState } from '@/shared/ui/Feedback';
import { PageHeader } from '@/shared/ui/PageHeader';
import { QueryView } from '@/shared/ui/QueryView';
import { Table } from '@/shared/ui/Table';
import { formulasQuery, type Formula } from './api';
import { WeightTable } from './WeightTable';

export function FormulaPage() {
  const formulas = useQuery(formulasQuery());
  return (
    <>
      <PageHeader title="Fórmula do Power Rating" />
      <QueryView query={formulas}>
        {(data) => {
          const active = data.find((formula) => formula.active);
          return (
            <>
              {active ? (
                <ActiveFormula formula={active} />
              ) : (
                <EmptyState title="Nenhuma fórmula ativa" />
              )}
              <VersionsCard formulas={data} />
            </>
          );
        }}
      </QueryView>
    </>
  );
}

function ActiveFormula({ formula: { version, provisional, parameters } }: { formula: Formula }) {
  const { componentWeights, attributes, positions } = parameters;
  const byPosition = (kind: 'attributes' | 'performance') =>
    Object.fromEntries(
      POSITIONS.map((position) => [POSITION_LABELS[position], positions[position][kind]]),
    );
  const labelled = Object.fromEntries(
    Object.entries(attributes).map(([name, weights]) => [componentLabel(name), weights]),
  );

  return (
    <>
      <Card
        title={`Versão ${version}`}
        description={
          provisional
            ? 'Os pesos desta versão são provisórios e servem para validar o sistema até a fórmula definitiva ser cadastrada.'
            : undefined
        }
        action={provisional && <Badge>Pesos provisórios</Badge>}
      >
        <ul>
          {Object.entries(componentWeights).map(([name, weight]) => (
            <li key={name}>
              {componentLabel(name)}: {formatPercent(weight)} do rating
            </li>
          ))}
          <li>
            Rating a partir de {formatInteger(parameters.minimumMinutes)} minutos na temporada, e
            provisório até {formatInteger(parameters.eligibleMinutes)}
          </li>
          <li>
            Desempenho com valor integral a partir de {formatInteger(parameters.fullSampleMinutes)}{' '}
            minutos
          </li>
        </ul>
      </Card>
      <Card title="Peso dos atributos por posição">
        <WeightTable caption="Peso dos atributos por posição" columns={byPosition('attributes')} />
      </Card>
      <Card title="Peso das estatísticas de desempenho por posição">
        <WeightTable
          caption="Peso das estatísticas de desempenho por posição"
          columns={byPosition('performance')}
        />
      </Card>
      <Card title="Composição de cada atributo">
        <WeightTable caption="Composição de cada atributo" columns={labelled} />
      </Card>
      {parameters.competitions.length > 0 && (
        <StrengthsCard competitions={parameters.competitions} />
      )}
    </>
  );
}

function StrengthsCard({ competitions }: { competitions: Formula['parameters']['competitions'] }) {
  return (
    <Card
      title="Força das competições"
      description="Vale só no ranking geral: o rating é multiplicado pela força média das competições disputadas, conforme os minutos em cada uma."
    >
      <Table caption="Força das competições">
        <thead>
          <tr>
            <th>Competição</th>
            <th data-numeric>Força</th>
          </tr>
        </thead>
        <tbody>
          {competitions.map(({ source, externalId, name, strength }) => (
            <tr key={`${source}-${externalId}`}>
              <th scope="row">{name}</th>
              <td data-numeric>{formatPercent(strength)}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}

function VersionsCard({ formulas }: { formulas: Formula[] }) {
  return (
    <Card title="Versões cadastradas">
      <Table caption="Versões cadastradas da fórmula">
        <thead>
          <tr>
            <th>Versão</th>
            <th>Nome</th>
            <th>Situação</th>
            <th>Cadastrada em</th>
          </tr>
        </thead>
        <tbody>
          {formulas.map(({ version, name, active, createdAt }) => (
            <tr key={version}>
              <th scope="row">{version}</th>
              <td>{name}</td>
              <td>{active ? 'Ativa' : 'Substituída'}</td>
              <td>{formatDateTime(createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </Table>
    </Card>
  );
}
