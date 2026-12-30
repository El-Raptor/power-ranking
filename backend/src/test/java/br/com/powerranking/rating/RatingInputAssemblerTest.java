package br.com.powerranking.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.player.Player;
import br.com.powerranking.player.Position;
import br.com.powerranking.rating.engine.RatingInput;
import br.com.powerranking.season.Season;
import br.com.powerranking.statistics.PlayerSeasonStatistics;
import br.com.powerranking.statistics.PlayerSeasonStatisticsRepository;
import br.com.powerranking.statistics.StatLine;
import br.com.powerranking.team.Team;
import java.util.List;
import org.junit.jupiter.api.Test;

class RatingInputAssemblerTest {

    private final Season league = season(1);
    private final Season cup = season(2);
    private final Player player = mock(Player.class);

    @Test
    void addsTheNumbersOfAPlayerWhoChangedTeams() {
        var input = assemble(row(league, 1, 1565), row(league, 2, 210));

        assertThat(input.minutes()).isEqualTo(1775);
        assertThat(input.teamId()).isEqualTo(1);
    }

    @Test
    void countsOnceTheSeasonRepeatedByTheSource() {
        assertThat(assemble(row(league, 1, 2017), row(league, 2, 2018)).minutes()).isEqualTo(2018);
    }

    @Test
    void trustsConsolidatedNumbersEvenWhenTheyAreSimilar() {
        when(league.isConsolidated()).thenReturn(true);

        assertThat(assemble(row(league, 1, 1000), row(league, 2, 1001)).minutes()).isEqualTo(2001);
    }

    @Test
    void addsCompetitionsEvenWhenTheMinutesAreSimilar() {
        assertThat(assemble(row(league, 1, 900), row(cup, 1, 900)).minutes()).isEqualTo(1800);
    }

    @Test
    void weighsTheStrengthOfEachCompetitionByMinutes() {
        assertThat(assemble(row(league, 1, 900), row(cup, 1, 300)).competitionFactor())
                .isCloseTo((0.8 * 900 + 1.0 * 300) / 1200, within(1e-9));
    }

    @Test
    void choosesTheTeamByTheMinutesOfAllCompetitions() {
        assertThat(assemble(row(league, 1, 1000), row(league, 2, 700), row(cup, 2, 600)).teamId()).isEqualTo(2);
    }

    private RatingInput assemble(PlayerSeasonStatistics... rows) {
        var statistics = mock(PlayerSeasonStatisticsRepository.class);
        when(statistics.findBySeasonIdInOrderById(any())).thenReturn(List.of(rows));
        return new RatingInputAssembler(statistics, mock(FootballMatchRepository.class))
                .assemble(List.of(new CountedSeason(league, 0.8), new CountedSeason(cup, 1)))
                .getFirst();
    }

    private static Season season(long id) {
        var season = mock(Season.class);
        when(season.getId()).thenReturn(id);
        return season;
    }

    private PlayerSeasonStatistics row(Season season, long teamId, int minutes) {
        var team = mock(Team.class);
        when(team.getId()).thenReturn(teamId);
        var row = new PlayerSeasonStatistics(season, team, player);
        row.update(Position.FORWARD, 10, new StatLine(minutes, 1, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null));
        return row;
    }
}
