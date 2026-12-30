package br.com.powerranking.provider.demo;

import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.player.Position;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.SeasonData;
import br.com.powerranking.provider.model.TeamData;
import br.com.powerranking.statistics.StatLine;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Gera sempre a mesma liga: a semente é fixa e nenhum dado corresponde a pessoas ou clubes reais. */
class DemoLeagueGenerator {

    private static final long SEED = 2024;
    private static final LocalDate SEASON_START = LocalDate.of(2024, 3, 2);
    private static final int FULL_MATCH = 90;

    private static final List<String> TEAM_NAMES = List.of(
            "Aurora FC", "Serra Azul", "Porto Lunar", "Real Cerrado", "Atlético Farol", "União Cascata",
            "Vento Sul", "Estrela do Mangue", "Esporte Ipê", "Nova Bruma", "Trovão da Mata", "Clube Alvorada");
    private static final List<String> FIRST_NAMES = List.of(
            "Aldrin", "Brenão", "Caiuá", "Dório", "Enzito", "Fabrício", "Gael", "Heitor", "Ivanildo", "Joca",
            "Kauê", "Lázaro", "Murilo", "Nando", "Otto", "Peri", "Quirino", "Ruan", "Sávio", "Tadeu");
    private static final List<String> LAST_NAMES = List.of(
            "Alecrim", "Brasa", "Cobalto", "Duna", "Estrada", "Faísca", "Granito", "Horizonte", "Íris", "Jatobá",
            "Lagoa", "Marfim", "Neblina", "Orvalho", "Pedreira", "Quartzo", "Relva", "Sereno", "Trigueiro");

    /** Titulares vêm primeiro em cada posição; os demais entram como reservas. */
    private static final Map<Position, Integer> SQUAD_SIZE = squadOf(2, 6, 6, 5);
    private static final Map<Position, Integer> LINEUP = squadOf(1, 4, 3, 3);

    private final Random random = new Random(SEED);
    private final Map<Long, Double> skillByPlayer = new HashMap<>();

    DemoLeague generate() {
        var teams = generateTeams();
        var squads = new LinkedHashMap<Long, List<PlayerData>>();
        teams.forEach(team -> squads.put(team.externalId(), generateSquad(team)));

        var matches = new ArrayList<MatchData>();
        var statistics = new HashMap<Long, List<PlayerMatchData>>();
        for (var pairing : schedule(teams)) {
            long matchId = matches.size() + 1L;
            var home = playMatch(squads.get(pairing.home().externalId()), pairing.home());
            var away = playMatch(squads.get(pairing.away().externalId()), pairing.away());
            int homeGoals = goalsOf(home);
            int awayGoals = goalsOf(away);
            matches.add(toMatch(matchId, pairing, homeGoals, awayGoals));

            var lines = new ArrayList<PlayerMatchData>();
            home.forEach(performance -> lines.add(performance.toData(awayGoals)));
            away.forEach(performance -> lines.add(performance.toData(homeGoals)));
            statistics.put(matchId, lines);
        }
        var season = new SeasonData("2024", SEASON_START, SEASON_START.plusWeeks(2L * (teams.size() - 1)), true);
        var competition = new CompetitionData(
                "Liga Demo (dados fictícios)", CompetitionType.LEAGUE, "Demonstração", null, season);
        return new DemoLeague(competition, teams, squads, matches, statistics);
    }

    private static Map<Position, Integer> squadOf(int goalkeepers, int defenders, int midfielders, int forwards) {
        var squad = new LinkedHashMap<Position, Integer>();
        squad.put(Position.GOALKEEPER, goalkeepers);
        squad.put(Position.DEFENDER, defenders);
        squad.put(Position.MIDFIELDER, midfielders);
        squad.put(Position.FORWARD, forwards);
        return Collections.unmodifiableMap(squad);
    }

    private static List<TeamData> generateTeams() {
        var teams = new ArrayList<TeamData>();
        for (var name : TEAM_NAMES) {
            teams.add(new TeamData(teams.size() + 1L, name, "Demonstração", null));
        }
        return teams;
    }

    private List<PlayerData> generateSquad(TeamData team) {
        double teamSkill = random.nextGaussian() * 0.15;
        var squad = new ArrayList<PlayerData>();
        SQUAD_SIZE.forEach((position, amount) -> {
            for (int index = 0; index < amount; index++) {
                long id = team.externalId() * 100 + squad.size();
                skillByPlayer.put(id, Math.clamp(1 + teamSkill + random.nextGaussian() * 0.25, 0.4, 1.8));
                squad.add(new PlayerData(
                        id,
                        pick(FIRST_NAMES) + " " + pick(LAST_NAMES),
                        position,
                        LocalDate.of(1990 + random.nextInt(16), 1 + random.nextInt(12), 1 + random.nextInt(28)),
                        168 + random.nextInt(27),
                        "Demonstração",
                        null));
            }
        });
        return squad;
    }

    private String pick(List<String> options) {
        return options.get(random.nextInt(options.size()));
    }

    /** Turno e returno pelo método do círculo. */
    private static List<Pairing> schedule(List<TeamData> teams) {
        var rotation = new ArrayList<>(teams);
        var firstLeg = new ArrayList<Pairing>();
        int rounds = teams.size() - 1;
        for (int round = 1; round <= rounds; round++) {
            for (int index = 0; index < teams.size() / 2; index++) {
                var first = rotation.get(index);
                var second = rotation.get(teams.size() - 1 - index);
                firstLeg.add(round % 2 == 0 ? new Pairing(round, first, second) : new Pairing(round, second, first));
            }
            Collections.rotate(rotation.subList(1, rotation.size()), 1);
        }
        var schedule = new ArrayList<>(firstLeg);
        firstLeg.forEach(leg -> schedule.add(new Pairing(leg.round() + rounds, leg.away(), leg.home())));
        return schedule;
    }

    private static MatchData toMatch(long id, Pairing pairing, int homeGoals, int awayGoals) {
        Instant kickoff = SEASON_START.plusWeeks(pairing.round() - 1L)
                .atTime(19, 0)
                .toInstant(ZoneOffset.UTC)
                .plus(id % 6, ChronoUnit.HOURS);
        return new MatchData(
                id,
                "Rodada " + pairing.round(),
                kickoff,
                MatchStatus.FINISHED,
                pairing.home().externalId(),
                pairing.away().externalId(),
                homeGoals,
                awayGoals);
    }

    private List<Performance> playMatch(List<PlayerData> squad, TeamData team) {
        var performances = new ArrayList<Performance>();
        LINEUP.forEach((position, starters) -> {
            var candidates = squad.stream().filter(player -> player.position() == position).toList();
            var selected = new ArrayList<>(candidates.subList(0, starters));
            // Rodízio ocasional para que reservas também acumulem minutos.
            if (random.nextInt(5) == 0) {
                selected.set(random.nextInt(starters), candidates.get(starters));
            }
            boolean substitution = position != Position.GOALKEEPER && random.nextBoolean();
            int leaving = substitution ? random.nextInt(selected.size()) : -1;
            int exitMinute = 55 + random.nextInt(30);
            for (int index = 0; index < selected.size(); index++) {
                int minutes = index == leaving ? exitMinute : FULL_MATCH;
                performances.add(perform(selected.get(index), team, minutes));
            }
            if (substitution) {
                performances.add(perform(candidates.getLast(), team, FULL_MATCH - exitMinute));
            }
        });
        return performances;
    }

    private Performance perform(PlayerData player, TeamData team, int minutes) {
        var profile = Profile.of(player.position());
        double factor = skillByPlayer.get(player.externalId()) * minutes / FULL_MATCH;
        int shots = poisson(profile.shots() * factor);
        int shotsOnTarget = binomial(shots, 0.4);
        int duels = poisson(profile.duels() * minutes / FULL_MATCH);
        int dribbles = poisson(profile.dribbles() * factor);
        int goals = binomial(shotsOnTarget, 0.32);
        int assists = poisson(profile.assists() * factor);
        int saves = player.position() == Position.GOALKEEPER ? poisson(3 * factor) : 0;
        double rating = 6.4
                + (skillByPlayer.get(player.externalId()) - 1) * 0.9
                + goals * 0.9
                + assists * 0.6
                + saves * 0.1
                + random.nextGaussian() * 0.35;
        return new Performance(player, team, minutes, goals, assists, shots, shotsOnTarget,
                poisson(profile.passes() * factor), poisson(profile.keyPasses() * factor),
                poisson(profile.tackles() * factor), poisson(profile.blocks() * factor),
                poisson(profile.interceptions() * factor), duels, binomial(duels, 0.5),
                dribbles, binomial(dribbles, 0.55), poisson(1.2 * factor), poisson(1.1), binomial(1, 0.12),
                binomial(1, 0.006), saves, Math.round(Math.clamp(rating, 4, 10) * 10) / 10.0);
    }

    private static int goalsOf(List<Performance> performances) {
        return performances.stream().mapToInt(Performance::goals).sum();
    }

    private int poisson(double mean) {
        double limit = Math.exp(-mean);
        double product = random.nextDouble();
        int count = 0;
        while (product > limit) {
            product *= random.nextDouble();
            count++;
        }
        return count;
    }

    private int binomial(int trials, double probability) {
        int successes = 0;
        for (int trial = 0; trial < trials; trial++) {
            if (random.nextDouble() < probability) {
                successes++;
            }
        }
        return successes;
    }

    private record Pairing(int round, TeamData home, TeamData away) {
    }

    /** Médias por 90 minutos de um jogador típico da posição. */
    private record Profile(
            double shots, double passes, double keyPasses, double assists, double tackles, double blocks,
            double interceptions, double duels, double dribbles) {

        static Profile of(Position position) {
            return switch (position) {
                case GOALKEEPER -> new Profile(0, 25, 0.05, 0.01, 0.1, 0, 0.1, 0.6, 0.05);
                case DEFENDER -> new Profile(0.6, 48, 0.6, 0.05, 2, 0.7, 1.4, 9, 0.6);
                case MIDFIELDER -> new Profile(1.3, 45, 1.4, 0.13, 1.8, 0.3, 1, 10, 1.6);
                case FORWARD -> new Profile(2.6, 24, 1.1, 0.14, 0.7, 0.1, 0.4, 11, 2.4);
            };
        }
    }

    private record Performance(
            PlayerData player, TeamData team, int minutes, int goals, int assists, int shots, int shotsOnTarget,
            int passes, int keyPasses, int tackles, int blocks, int interceptions, int duels, int duelsWon,
            int dribbles, int dribblesCompleted, int foulsDrawn, int foulsCommitted, int yellowCards, int redCards,
            int saves, double rating) {

        PlayerMatchData toData(int goalsConceded) {
            boolean goalkeeper = player.position() == Position.GOALKEEPER;
            var line = new StatLine(minutes, goals, assists, shots, shotsOnTarget, passes, keyPasses, tackles, blocks,
                    interceptions, duels, duelsWon, dribbles, dribblesCompleted, foulsDrawn, foulsCommitted,
                    yellowCards, redCards, goalkeeper ? saves : null, goalkeeper ? goalsConceded : null, rating);
            return new PlayerMatchData(player, team.externalId(), line);
        }
    }
}
