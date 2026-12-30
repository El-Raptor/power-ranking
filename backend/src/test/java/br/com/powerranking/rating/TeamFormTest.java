package br.com.powerranking.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import br.com.powerranking.match.FootballMatch;
import br.com.powerranking.team.Team;
import java.util.List;
import org.junit.jupiter.api.Test;

class TeamFormTest {

    private final Team first = team(1);
    private final Team second = team(2);

    @Test
    void calculatesTheShareOfPointsWon() {
        var form = new TeamForm(List.of(match(first, second, 2, 0), match(second, first, 1, 1)));

        assertThat(form.pointsShareOf(1L)).isCloseTo(4 / 6.0, within(1e-9));
        assertThat(form.pointsShareOf(2L)).isCloseTo(1 / 6.0, within(1e-9));
    }

    @Test
    void isUnknownForTeamsWithoutMatches() {
        assertThat(new TeamForm(List.of()).pointsShareOf(1L)).isNull();
    }

    private static Team team(long id) {
        var team = mock(Team.class);
        when(team.getId()).thenReturn(id);
        return team;
    }

    private static FootballMatch match(Team home, Team away, int homeScore, int awayScore) {
        var match = mock(FootballMatch.class);
        when(match.hasFinalScore()).thenReturn(true);
        when(match.getHomeTeam()).thenReturn(home);
        when(match.getAwayTeam()).thenReturn(away);
        when(match.getHomeScore()).thenReturn(homeScore);
        when(match.getAwayScore()).thenReturn(awayScore);
        return match;
    }
}
