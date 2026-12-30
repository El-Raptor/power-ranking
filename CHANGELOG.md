# Changelog

O formato segue o [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e o projeto adota o [SemVer](https://semver.org/lang/pt-BR/).

## [Não lançado]

## [0.2.0] - 2026-12-30

### Adicionado

- Escudos dos times e fotos dos jogadores servidos pelo próprio app, com cache local.
- Temporadas de 2025 e 2026, com o Mundial de Clubes e a Copa do Mundo. A coleta delas exige um plano pago da API-Football.
- Variável `API_FOOTBALL_PLAN`, que define temporadas, ritmo e páginas permitidas.
- Fórmula 0.3.0, com as forças do Mundial de Clubes e da Copa do Mundo.

### Alterado

- A coleta começa pelas temporadas mais recentes e não consulta as que o plano não cobre.
- `GET /api/collections` informa `availability` no lugar de `enabled`.

### Corrigido

- Abas abertas antes de uma atualização são recarregadas em vez de falhar ao trocar de página.
- Datas de temporada impossíveis informadas pela fonte são substituídas pelo ano inteiro.

## [0.1.0] - 2026-12-30

### Adicionado

- Coleta retomável da API-Football, com limite de requisições, reserva de cota, novas tentativas e registro da última e da próxima coleta.
- Ligas nacionais dos dez países da CONMEBOL, competições da CONMEBOL e Copa Intercontinental da FIFA, na temporada de 2024.
- Liga fictícia para demonstração e desenvolvimento sem chave.
- Consolidação da temporada a partir das partidas detalhadas.
- Motor do Power Rating com fórmulas versionadas e componentes auditáveis. Os pesos e as forças das competições são provisórios.
- Ranking geral, que soma todas as competições do ano e ajusta o rating pela força de cada uma, e ranking próprio de cada liga.
- API REST de competições, temporadas, times, jogadores, partidas, rankings, fórmulas e coletas.
- Frontend com painel, rankings de jogadores e times, página do jogador, comparação e fórmula.
