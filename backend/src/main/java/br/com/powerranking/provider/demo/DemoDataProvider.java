package br.com.powerranking.provider.demo;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.TeamData;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.stereotype.Component;

/** Fonte fictícia e determinística para demonstração, desenvolvimento e testes. */
@Component
@ConditionalOnBooleanProperty("providers.demo.enabled")
class DemoDataProvider implements FootballDataProvider {

    private final DemoLeague league = new DemoLeagueGenerator().generate();

    @Override
    public DataSource source() {
        return DataSource.DEMO;
    }

    @Override
    public CompetitionData fetchCompetition(SeasonKey season) {
        return league.competition();
    }

    @Override
    public List<TeamData> fetchTeams(SeasonKey season) {
        return league.teams();
    }

    @Override
    public List<MatchData> fetchMatches(SeasonKey season) {
        return league.matches();
    }

    @Override
    public List<PlayerSeasonData> fetchPlayers(SeasonKey season, long teamExternalId) {
        return league.playersOf(teamExternalId);
    }

    @Override
    public List<PlayerMatchData> fetchMatchStatistics(long matchExternalId) {
        return league.statisticsOf(matchExternalId);
    }
}
