# Fórmula do Power Rating

> Os pesos da versão **0.3.0 são provisórios**. Foram escolhidos para validar o sistema, porque os valores originais ainda não foram transcritos (seção 10 da especificação). As forças das competições também são estimativas, e não um índice oficial.

## Como funciona

1. Cada estatística é convertida para "por 90 minutos" ou para uma taxa de aproveitamento.
2. O valor vira um percentil, de 0 a 100, entre os jogadores da mesma posição com minutos suficientes na temporada. Empates recebem o percentil médio, e a escala se inverte quando menos é melhor, como em gols sofridos.
3. Os percentis são combinados em três componentes:

| Componente | Peso | Cálculo                                                                                                         |
| ---------- | ---- | --------------------------------------------------------------------------------------------------------------- |
| Atributos  | 50%  | Ataque, técnica, tática, defesa e criatividade. Goleiros usam defesas de chutes, distribuição e domínio de área |
| Desempenho | 40%  | Gols, assistências, cartões e nota média, multiplicados pelo fator de amostra                                   |
| Contexto   | 10%  | Aproveitamento de pontos do time                                                                                |

O **fator de amostra** é `min(1, minutos / 1800)` e impede que poucos minutos gerem uma nota alta.

| Minutos na temporada | Situação                                                                 |
| -------------------- | ------------------------------------------------------------------------ |
| Menos de 90          | Sem rating                                                               |
| De 90 a 899          | Rating provisório, fora do ranking padrão e sem influência nos percentis |
| 900 ou mais          | Elegível                                                                 |

Informação ausente não vale zero: o item sai da conta e seu peso é redistribuído entre os demais.

O rating de um **time** é a média dos ratings do elenco, ponderada pelos minutos de cada jogador naquele time.

## Ranking geral

No ranking geral, os números de todas as competições do ano são somados antes do cálculo, e os percentis comparam jogadores de todas elas. Como o mesmo desempenho vale mais em um campeonato mais forte, o resultado é ajustado:

```
rating = (atributos + desempenho + contexto) × força média das competições
```

A força média é ponderada pelos minutos do jogador em cada competição. Quem jogou 900 minutos em uma liga de força 0,8 e 300 em uma copa de força 1,0 tem força média 0,85.

| Força       | Competições                                                        |
| ----------- | ------------------------------------------------------------------ |
| 1,00        | Brasil, Libertadores, Recopa, Copa América e Copa Intercontinental |
| 0,95 e 0,90 | Argentina (0,95) e Sul-Americana (0,90)                            |
| 0,85        | Colômbia, Equador e Uruguai                                        |
| 0,80 e 0,75 | Chile e Paraguai (0,80) e Peru (0,75)                              |
| 0,70        | Bolívia e Venezuela                                                |

- Só contam as competições listadas em `competitions`, na fórmula.
- Cada execução guarda quais competições considerou e com que força, e cada rating guarda o ajuste aplicado.
- No ranking de times entram apenas os que disputam uma das ligas nacionais. Seleções e convidados de copas ficam de fora.

Os pesos completos aparecem na página Fórmula do app e nas migrações [V2](../backend/src/main/resources/db/migration/V2__seed_provisional_formula.sql), [V5](../backend/src/main/resources/db/migration/V5__seed_competition_strengths.sql) e [V6](../backend/src/main/resources/db/migration/V6__seed_recent_international_competitions.sql).

## Como cadastrar uma nova versão

As versões são imutáveis. Cadastrar uma nova a torna ativa, e os ratings antigos continuam disponíveis no histórico.

1. Obtenha a fórmula atual em `GET /api/formulas` e copie o campo `parameters` para um arquivo `formula.json`, neste formato:

   ```json
   {
     "version": "1.0.0",
     "name": "Fórmula original",
     "provisional": false,
     "parameters": {}
   }
   ```

2. Ajuste os pesos dentro de `parameters`. A escala deles é livre, porque o cálculo usa a proporção entre os itens. A exceção é `strength`, em `competitions`, que vai de 0 (exclusivo) a 1.
3. Cadastre a versão. Os rankings são refeitos na próxima coleta. Para não esperar, recalcule uma temporada (aqui, a de id 2):

   ```powershell
   curl.exe -X POST http://localhost:8080/api/formulas -H "Content-Type: application/json" --data-binary "@formula.json"
   curl.exe -X POST http://localhost:8080/api/seasons/2/ratings
   ```

O recálculo usa apenas o banco local, sem consumir a cota da API.
