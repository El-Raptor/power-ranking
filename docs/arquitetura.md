# Arquitetura

O backend é um monólito modular. Cada pacote em `br.com.powerranking` corresponde a um módulo:

| Pacote                                             | Responsabilidade                                                         |
| -------------------------------------------------- | ------------------------------------------------------------------------ |
| `provider`                                         | Porta `FootballDataProvider` e seus adaptadores (`apifootball`, `demo`)  |
| `collection`                                       | Etapas da coleta, controle do que já foi coletado, consolidação e agenda |
| `competition`, `season`, `team`, `player`, `match` | Cadastros e consultas                                                    |
| `statistics`                                       | Números do jogador por temporada e por partida                           |
| `rating.engine`                                    | Cálculo puro, sem Spring, banco ou relógio                               |
| `rating.formula`                                   | Versões da fórmula                                                       |
| `rating`                                           | Execução do cálculo, rankings e histórico                                |
| `infrastructure`                                   | Erros, paginação e configuração                                          |

O frontend é organizado por funcionalidade em `src/features`. O código reutilizável fica em `src/shared`, e as rotas e o layout, em `src/app`.

## Imagens

Escudos e fotos passam por `/media`, no nginx do frontend, que busca cada arquivo na fonte uma vez e o guarda em um volume. A chave é o id da fonte, o que dispensa casar nomes de times. O caminho aceita só imagens de times, jogadores e competições, para não virar um proxy aberto.

## Pontos de extensão

- **Nova fonte de dados:** implemente `FootballDataProvider` e adicione um valor em `DataSource`. Coleta, cálculo e telas não mudam.
- **Nova etapa de coleta:** crie um `CollectionStep` com `@Order`.
- **Nova métrica na fórmula:** adicione um valor ao enum `Statistic`.
- **Novos pesos:** cadastre uma versão da fórmula, sem alterar código (veja [formula.md](formula.md)).

## Ranking geral

O ranking geral de um ano é uma temporada comum de uma competição do tipo `COMBINED`, criada quando a primeira competição da fórmula fica pronta. Assim, rankings, histórico, comparação e filtros funcionam nele sem código próprio. `SeasonScope` traduz essa temporada nas temporadas de origem, e `CountedSeasonResolver` aplica a lista de competições da fórmula. O recálculo ocorre uma vez, ao fim de cada execução da coleta, e só se algo mudou.

## Diferenças em relação à especificação

| Especificação                                      | Implementação                                                | Motivo                                                                                                     |
| -------------------------------------------------- | ------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------- |
| SofaScore como fonte                               | API-Football                                                 | O SofaScore recusa clientes automatizados (403)                                                            |
| Coluna `sofascore_id`                              | `source` + `external_id`                                     | Permite mais de uma fonte                                                                                  |
| Atributos coletados em `player_attribute_snapshot` | Atributos calculados e gravados em `player_rating_component` | A API-Football não oferece os cinco atributos. Cada cálculo é preservado, então o histórico se mantém      |
| `team_player` com `valid_from` e `valid_to`        | Uma linha por jogador, time e temporada nas estatísticas     | A fonte não informa as datas nessas consultas. Transferências criam linhas novas, sem apagar as anteriores |
| Só jogadores                                       | Jogadores e times                                            | Definido no início do projeto                                                                              |
| 24 competições da seção 18, temporada 2026         | 20 competições de 2024 a 2026: ligas, CONMEBOL e FIFA        | A coleta de 2025 e 2026 depende de um plano pago. As copas nacionais ainda não foram incluídas             |
| ContextScore com força da competição (opcional)    | Multiplicador do rating, em `competition_factor`             | Com 10% do peso, o contexto quase não diferenciaria as ligas. O valor continua gravado em separado         |
| Teste de carga                                     | Não implementado                                             | Previsto para uma etapa futura                                                                             |
| Pé preferido do jogador                            | Não coletado                                                 | Não aparece nas consultas utilizadas                                                                       |

Foi acrescentada a tabela `rating_run`, que agrupa os ratings de uma mesma execução, e `rating_run_season`, com as temporadas e forças consideradas. O ranking atual é sempre o da execução mais recente.
