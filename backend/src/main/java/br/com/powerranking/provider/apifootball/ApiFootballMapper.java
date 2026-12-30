package br.com.powerranking.provider.apifootball;

import br.com.powerranking.competition.CompetitionType;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.player.Position;
import br.com.powerranking.provider.ProviderException;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.FixtureItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.FixturePlayersItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.LeagueItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.LeagueSeason;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.PlayerItem;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.Profile;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.Statistics;
import br.com.powerranking.provider.apifootball.ApiFootballDtos.TeamItem;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.SeasonData;
import br.com.powerranking.provider.model.TeamData;
import br.com.powerranking.statistics.StatLine;
import java.time.LocalDate;
import java.time.Month;
import java.util.Optional;
import java.util.stream.Stream;

/** Traduz o formato da API-Football para o modelo do sistema. */
class ApiFootballMapper {

    CompetitionData toCompetition(LeagueItem item, int year) {
        var season = item.seasons().stream()
                .filter(candidate -> candidate.year() == year)
                .findFirst()
                .orElseThrow(() -> new ProviderException("Temporada %d inexistente na API-Football".formatted(year)));
        return new CompetitionData(
                item.league().name(),
                "Cup".equals(item.league().type()) ? CompetitionType.CUP : CompetitionType.LEAGUE,
                item.country().name(),
                item.league().logo(),
                toSeason(year, season));
    }

    /** A fonte às vezes informa um fim anterior ao início. Nesse caso, vale o ano inteiro. */
    private static SeasonData toSeason(int year, LeagueSeason season) {
        boolean validDates = season.start() == null || season.end() == null || !season.end().isBefore(season.start());
        return new SeasonData(
                String.valueOf(year),
                validDates ? season.start() : LocalDate.of(year, Month.JANUARY, 1),
                validDates ? season.end() : LocalDate.of(year, Month.DECEMBER, 31),
                season.coverage().fixtures().playerStatistics());
    }

    TeamData toTeam(TeamItem item) {
        var team = item.team();
        return new TeamData(team.id(), team.name(), team.country(), team.logo());
    }

    MatchData toMatch(FixtureItem item) {
        return new MatchData(
                item.fixture().id(),
                item.league().round(),
                item.fixture().date() == null ? null : item.fixture().date().toInstant(),
                toStatus(item.fixture().status().shortName()),
                item.teams().home().id(),
                item.teams().away().id(),
                item.goals().home(),
                item.goals().away());
    }

    /** Vazio quando o jogador consta no elenco, mas não atuou pelo time na temporada. */
    Optional<PlayerSeasonData> toPlayerSeason(PlayerItem item, long teamExternalId) {
        return withMinutes(item)
                .filter(statistics -> statistics.team().id() == teamExternalId)
                .findFirst()
                .map(statistics -> new PlayerSeasonData(
                toPlayer(item.player(), toPosition(statistics.games().position())),
                Optional.ofNullable(statistics.games().appearences()).orElse(0),
                toStatLine(statistics)));
    }

    Stream<PlayerMatchData> toPlayerMatches(FixturePlayersItem item) {
        return item.players().stream().flatMap(player -> withMinutes(player)
                .map(statistics -> new PlayerMatchData(
                        toPlayer(player.player(), toPosition(statistics.games().position())),
                        item.team().id(),
                        toStatLine(statistics))));
    }

    private static Stream<Statistics> withMinutes(PlayerItem item) {
        return item.statistics().stream()
                .filter(statistics -> statistics.games().minutes() != null && statistics.games().minutes() > 0);
    }

    private static PlayerData toPlayer(Profile profile, Position position) {
        return new PlayerData(
                profile.id(),
                profile.name(),
                position,
                profile.birth() == null ? null : profile.birth().date(),
                toCentimeters(profile.height()),
                profile.nationality(),
                profile.photo());
    }

    private static StatLine toStatLine(Statistics statistics) {
        var counts = new EventCounts(isCovered(statistics));
        boolean goalkeeper = toPosition(statistics.games().position()) == Position.GOALKEEPER;
        return new StatLine(
                statistics.games().minutes(),
                counts.of(statistics.goals().total()),
                counts.of(statistics.goals().assists()),
                counts.of(statistics.shots().total()),
                counts.of(statistics.shots().on()),
                counts.of(statistics.passes().total()),
                counts.of(statistics.passes().key()),
                counts.of(statistics.tackles().total()),
                counts.of(statistics.tackles().blocks()),
                counts.of(statistics.tackles().interceptions()),
                counts.of(statistics.duels().total()),
                counts.of(statistics.duels().won()),
                counts.of(statistics.dribbles().attempts()),
                counts.of(statistics.dribbles().success()),
                counts.of(statistics.fouls().drawn()),
                counts.of(statistics.fouls().committed()),
                counts.of(statistics.cards().yellow()),
                counts.of(statistics.cards().red()),
                goalkeeper ? counts.of(statistics.goals().saves()) : null,
                goalkeeper ? counts.of(statistics.goals().conceded()) : null,
                statistics.games().rating());
    }

    /** Passes ou duelos registrados indicam que a fonte acompanhou os lances do jogador. */
    private static boolean isCovered(Statistics statistics) {
        return statistics.passes().total() != null || statistics.duels().total() != null;
    }

    /**
     * A API omite (null) contagens iguais a zero. Quando há cobertura do jogador, o null equivale a
     * "nenhuma ocorrência"; sem cobertura, continua significando ausência de informação.
     */
    private record EventCounts(boolean covered) {

        Integer of(Integer value) {
            return value == null && covered ? Integer.valueOf(0) : value;
        }
    }

    private static Position toPosition(String position) {
        return switch (position) {
            case "Goalkeeper", "G" -> Position.GOALKEEPER;
            case "Defender", "D" -> Position.DEFENDER;
            case "Midfielder", "M" -> Position.MIDFIELDER;
            case "Attacker", "Forward", "F" -> Position.FORWARD;
            case null, default -> null;
        };
    }

    private static MatchStatus toStatus(String status) {
        return switch (status) {
            case "FT", "AET", "PEN" -> MatchStatus.FINISHED;
            case "1H", "HT", "2H", "ET", "BT", "P", "SUSP", "INT", "LIVE" -> MatchStatus.IN_PROGRESS;
            case "CANC", "ABD", "AWD", "WO" -> MatchStatus.CANCELLED;
            case null, default -> MatchStatus.SCHEDULED;
        };
    }

    /** A API devolve a altura ora como "178", ora como "178 cm". */
    private static Integer toCentimeters(String height) {
        var digits = height == null ? "" : height.replaceAll("\\D", "");
        return digits.isEmpty() ? null : Integer.valueOf(digits);
    }
}
