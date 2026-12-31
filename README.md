# Power Ranking

**English** | [Português](README.pt-BR.md)

A web app that ranks football players and teams with its own index, the **Power Rating**, calculated from statistics that are collected and stored locally. It covers the national leagues of South America and the international competitions run by CONMEBOL and FIFA.

```
API-Football → collection → PostgreSQL → rating engine → REST API → React
```

## Features

- Player rankings with filters, and team rankings, for each year.
- An overall ranking that combines every competition, plus a ranking for each league.
- Player pages that show how the rating was built, season statistics and rating history.
- Side-by-side player comparison.
- Versioned rating formulas: new weights create a new version, and past ratings are kept.
- Data collection that resumes where it stopped and respects the API quota.

The interface is in Brazilian Portuguese.

## Tech stack

| Layer    | Technology                                                         |
| -------- | ------------------------------------------------------------------ |
| Backend  | Java 25, Spring Boot 4, WebClient, JPA/Hibernate, Flyway, Maven    |
| Database | PostgreSQL 17                                                      |
| Frontend | React 19, TypeScript, Vite, TanStack Query, React Router, Recharts |
| Tests    | JUnit, Mockito, Testcontainers, Vitest, Testing Library            |

## Getting started

You need Docker.

1. Copy `.env.example` to `.env` and set `API_FOOTBALL_KEY`, which you can get from the [API-Football dashboard](https://dashboard.api-football.com). Without a key, the app runs with a fictional demo league only.
2. Start everything:

   ```shell
   docker compose up -d --build
   ```

3. Open <http://localhost:3000>. The API is served at <http://localhost:8080/api>.

> [!WARNING]
> The API has **no authentication**, including the routes that start data collection and register formulas. Ports are bound to your machine only. Do not expose the app to the internet before protecting it.

### Environment variables

| Variable                             | Default        | Purpose                                                             |
| ------------------------------------ | -------------- | ------------------------------------------------------------------- |
| `API_FOOTBALL_KEY`                   | empty          | API-Football key                                                    |
| `API_FOOTBALL_PLAN`                  | `FREE`         | `FREE` or `PAID`. Sets the allowed seasons, request rate and paging |
| `DEMO_DATA_ENABLED`                  | `true`         | Loads the fictional demo league                                     |
| `POSTGRES_USER`, `POSTGRES_PASSWORD` | `powerranking` | Local database credentials                                          |

### Development

You need JDK 25, with `JAVA_HOME` pointing to it, and Node 22.12 or later.

| Task            | Folder     | Command                                |
| --------------- | ---------- | -------------------------------------- |
| Database        | root       | `docker compose up -d database`        |
| Backend         | `backend`  | `./mvnw spring-boot:run`               |
| Frontend        | `frontend` | `npm install`, then `npm run dev`      |
| Backend tests   | `backend`  | `./mvnw test` (Docker must be running) |
| Frontend tests  | `frontend` | `npm test`                             |
| Lint and format | `frontend` | `npm run lint` and `npm run format`    |

Tests never call the external API or use up its quota.

## How the Power Rating works

Each statistic is converted to a per-90-minutes value or a success rate. It then becomes a percentile from 0 to 100 among eligible players in the same position. The percentiles form three components:

| Component   | Weight | Based on                                                                                          |
| ----------- | ------ | ------------------------------------------------------------------------------------------------- |
| Attributes  | 50%    | Attack, technique, tactics, defence and creativity, with a separate set for goalkeepers           |
| Performance | 40%    | Goals, assists, cards and average match rating, reduced for players with fewer than 1,800 minutes |
| Context     | 10%    | Share of available points won by the player's team                                                |

- **Minutes played:** players need 900 minutes to be eligible. Those with 90 to 899 get a provisional rating, and those below 90 get none.
- **Overall ranking:** the rating is multiplied by the average strength of the competitions the player took part in, weighted by minutes.
- **Teams:** a team's rating is the average of its players' ratings, weighted by minutes.

> [!NOTE]
> The current weights and competition strengths are **provisional estimates**, not an official index.

## Competitions

| Group            | Competitions                                                                                                                                                  |
| ---------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| National leagues | Argentina (Copa de la Liga and Liga Profesional), Bolivia, Brazil, Chile, Colombia, Ecuador, Paraguay and Uruguay (Apertura and Clausura), Peru and Venezuela |
| CONMEBOL         | Libertadores, Sudamericana, Recopa and Copa América (2024)                                                                                                    |
| FIFA             | Intercontinental Cup, Club World Cup (2025) and World Cup (2026)                                                                                              |

The app is configured for 2024, 2025 and 2026. Each year is a separate season, so collecting a new one **adds** data and leaves the others unchanged.

The free API-Football plan only covers 2022 to 2024. To collect 2025 and 2026, subscribe to a paid plan, set `API_FOOTBALL_PLAN=PAID` in `.env` and run `docker compose up -d`.

World Cup qualifiers are left out: the source labels them as the 2026 season, but the matches took place from 2023 to 2025 and would count towards the wrong year.

To add a competition, include it under `collection.competitions` in [application.yml](backend/src/main/resources/application.yml) and register a [formula version](docs/formula.md) with its strength. Without a strength, it is collected but does not count towards the overall ranking.

## Data collection

Collection runs at startup, every day at 00:10 UTC, right after the quota resets, and when you click the dashboard button. Each run fetches only what is missing, in three phases. Each phase covers every competition before the next one starts:

1. **Teams and fixtures:** 3 requests per competition.
2. **Squad totals:** 1 to 3 requests per team. A competition enters the ranking once all its teams have arrived, marked as partial data.
3. **Match details:** 1 request per match. Season totals are then rebuilt from the matches.

The free plan allows 100 requests per day. At that rate, phases 1 and 2 for 2024 take about 10 days, and phase 3 about a month.

Competitions with details for fewer than 95% of their matches keep the squad totals from phase 2, which may omit some players.

## Crests and photos

Images come from API-Football and do not count towards the daily quota. The frontend server downloads each one on first use and keeps it in a Docker volume, outside the repository.

Club crests are trademarks. Check the usage rights before publishing the app.

## Main API routes

| Method and route                        | Returns or does                                 |
| --------------------------------------- | ----------------------------------------------- |
| `GET /api/competitions`                 | Competitions known so far                       |
| `GET /api/competitions/{id}/seasons`    | Seasons of a competition                        |
| `GET /api/rankings?seasonId={id}`       | Player ranking                                  |
| `GET /api/rankings/teams?seasonId={id}` | Team ranking                                    |
| `GET /api/players/{id}`                 | Player profile                                  |
| `GET /api/players/{id}/rating/history`  | Past ratings of a player                        |
| `GET /api/formulas`                     | Formula versions                                |
| `POST /api/formulas`                    | Registers a formula version and makes it active |
| `POST /api/seasons/{id}/ratings`        | Recalculates a season from local data           |
| `GET /api/collections`                  | Collection progress                             |
| `POST /api/collections`                 | Starts collecting pending data                  |

## Documentation

These documents are in Portuguese:

- [Architecture and differences from the specification](docs/arquitetura.md)
- [Power Rating formula and how to register a new version](docs/formula.md)
- [Changelog](CHANGELOG.md)

## Conventions

- Versions follow [SemVer](https://semver.org).
- Commits follow [Conventional Commits](https://www.conventionalcommits.org), with the scopes `backend`, `frontend` and `docs`.
