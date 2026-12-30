package br.com.powerranking.provider.demo;

import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.TeamData;
import br.com.powerranking.statistics.StatLine;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Liga fictícia completa. Os totais da temporada são derivados das partidas. */
record DemoLeague(
        CompetitionData competition,
        List<TeamData> teams,
        Map<Long, List<PlayerData>> squads,
        List<MatchData> matches,
        Map<Long, List<PlayerMatchData>> statisticsByMatch) {

    List<PlayerMatchData> statisticsOf(long matchId) {
        return statisticsByMatch.getOrDefault(matchId, List.of());
    }

    List<PlayerSeasonData> playersOf(long teamId) {
        return squads.getOrDefault(teamId, List.of()).stream().flatMap(this::seasonOf).toList();
    }

    private Stream<PlayerSeasonData> seasonOf(PlayerData player) {
        var lines = matches.stream()
                .flatMap(match -> statisticsOf(match.externalId()).stream())
                .filter(statistics -> statistics.player().externalId() == player.externalId())
                .map(PlayerMatchData::stats)
                .toList();
        return lines.stream()
                .reduce(StatLine::plus)
                .map(total -> new PlayerSeasonData(player, lines.size(), total))
                .stream();
    }
}
