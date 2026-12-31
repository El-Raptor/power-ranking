# Power Ranking

[English](README.md) | **Português**

Ranking de jogadores e times de futebol com um índice próprio, o **Power Rating**, calculado a partir de estatísticas coletadas e guardadas localmente.

```
API-Football → coleta → PostgreSQL → motor de cálculo → API REST → React
```

| Camada   | Tecnologia                                                         |
| -------- | ------------------------------------------------------------------ |
| Backend  | Java 25, Spring Boot 4, WebClient, JPA/Hibernate, Flyway, Maven    |
| Banco    | PostgreSQL 17                                                      |
| Frontend | React 19, TypeScript, Vite, TanStack Query, React Router, Recharts |
| Testes   | JUnit, Mockito, Testcontainers, Vitest, Testing Library            |

## Como executar

Pré-requisito: Docker.

1. Copie `.env.example` para `.env` e preencha `API_FOOTBALL_KEY`. Sem a chave, o app funciona só com a liga fictícia.
2. Suba tudo:

   ```powershell
   docker compose up -d --build
   ```

3. Abra <http://localhost:3000>. A API responde em <http://localhost:8080/api>.

As portas ficam restritas à sua máquina. A API ainda **não tem autenticação**, inclusive nas rotas que iniciam a coleta e cadastram fórmulas. Não a publique na internet antes de protegê-la.

### Desenvolvimento

Requer JDK 25 (com `JAVA_HOME` apontando para ele) e Node 22.12 ou superior.

| Tarefa            | Pasta      | Comando                                 |
| ----------------- | ---------- | --------------------------------------- |
| Banco             | raiz       | `docker compose up -d database`         |
| Backend           | `backend`  | `./mvnw spring-boot:run`                |
| Frontend          | `frontend` | `npm install` e `npm run dev`           |
| Testes (backend)  | `backend`  | `./mvnw test` (precisa do Docker ativo) |
| Testes (frontend) | `frontend` | `npm test`                              |
| Lint e formatação | `frontend` | `npm run lint` e `npm run format`       |

Os testes nunca acessam a API externa nem consomem a cota.

## Competições

O app acompanha as ligas nacionais dos dez países da CONMEBOL e as competições internacionais de CONMEBOL e FIFA. Há dois tipos de ranking:

- **Ranking geral:** soma os números de cada jogador em todas as competições e ajusta o rating pela força delas.
- **Ranking de cada liga:** compara apenas quem atua nela. Copas não têm ranking próprio, porque poucos jogadores somam minutos suficientes.

| Grupo           | Competições                                                                                                                                           |
| --------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- |
| Ligas nacionais | Argentina (Copa de la Liga e Liga Profesional), Bolívia, Brasil, Chile, Colômbia, Equador, Paraguai e Uruguai (Apertura e Clausura), Peru e Venezuela |
| CONMEBOL        | Libertadores, Sul-Americana, Recopa e Copa América (2024)                                                                                             |
| FIFA            | Copa Intercontinental, Mundial de Clubes (2025) e Copa do Mundo (2026)                                                                                |

Estão configurados os anos de 2024, 2025 e 2026. Cada ano é uma temporada à parte: coletar um novo **acrescenta** dados e não altera os anteriores. O ano é escolhido no topo da página e aparece ali assim que tiver ranking.

O plano gratuito da API-Football só dá acesso a 2022–2024. Para coletar 2025 e 2026, assine um plano pago no [painel da API-Football](https://dashboard.api-football.com), defina `API_FOOTBALL_PLAN=PAID` no `.env` e rode `docker compose up -d`.

As Eliminatórias da Copa ficam de fora: a fonte as registra na temporada 2026, mas os jogos são de 2023 a 2025 e contariam no ano errado.

Para acrescentar uma competição, inclua-a em `collection.competitions`, no [application.yml](backend/src/main/resources/application.yml), e cadastre uma [versão da fórmula](docs/formula.md) com a força dela. Sem a força, ela é coletada, mas não conta no ranking geral.

## Coleta de dados

A coleta roda ao iniciar, todos os dias às 00:10 UTC (logo após a renovação da cota) e pelo botão do painel. Cada execução busca apenas o que falta.

O plano gratuito da API-Football permite 100 requisições por dia, 10 por minuto, 3 páginas por consulta e temporadas de 2022 a 2024. Por isso, os dados chegam em três fases, e cada uma percorre todas as competições antes da seguinte:

1. **Times e calendário** (3 requisições por competição).
2. **Resumo dos elencos** (de 1 a 3 requisições por time). A competição entra no ranking assim que todos os seus times chegam, com o aviso "Dados parciais". O resumo da fonte pode omitir jogadores e repete os números de alguns atletas transferidos no time novo.
3. **Partidas detalhadas** (1 requisição por jogo). Quando chegam, os totais são refeitos a partir delas.

Paraguai, Venezuela, Clausura do Uruguai e Recopa não têm dados por partida na fonte em 2024 e permanecem com o resumo. O mesmo vale para uma competição com menos de 95% das partidas cobertas.

Com o plano gratuito, as fases 1 e 2 levam cerca de 10 dias, e a fase 3, cerca de um mês. Com `API_FOOTBALL_PLAN=PAID`, o ritmo e o número de páginas aumentam sozinhos.

## Escudos e fotos

As imagens vêm da API-Football pelo id do time ou do jogador e não gastam a cota diária. O nginx do frontend baixa cada uma no primeiro uso e a guarda no volume `media-cache`, então elas não ocupam o repositório. Sem imagem, o app mostra as iniciais.

Os escudos são marcas dos clubes. Verifique os direitos de uso antes de publicar o app.

## Documentação

- [Arquitetura e diferenças em relação à especificação](docs/arquitetura.md)
- [Fórmula do Power Rating e como cadastrar outra versão](docs/formula.md)

## Convenções

- Versões seguem o [SemVer](https://semver.org/lang/pt-BR/) e ficam registradas no [CHANGELOG](CHANGELOG.md).
- Commits seguem o [Conventional Commits](https://www.conventionalcommits.org/pt-br/), com os escopos `backend`, `frontend` e `docs`. Exemplo: `feat(backend): adiciona filtro por idade no ranking`.
