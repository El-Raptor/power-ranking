package br.com.powerranking.provider;

import br.com.powerranking.provider.model.CompetitionData;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.provider.model.PlayerMatchData;
import br.com.powerranking.provider.model.PlayerSeasonData;
import br.com.powerranking.provider.model.TeamData;
import java.util.List;

/**
 * Porta de entrada dos dados de futebol. Trocar ou adicionar uma fonte significa criar outra
 * implementação; coleta, cálculo e API não conhecem o formato de nenhuma delas.
 *
 * <p>Falhas são sinalizadas com {@link ProviderException}.
 */
public interface FootballDataProvider {

    DataSource source();

    /** Falso quando o acesso contratado não inclui a temporada. Evita gastar cota com recusas certas. */
    default boolean covers(SeasonKey season) {
        return true;
    }

    CompetitionData fetchCompetition(SeasonKey season);

    List<TeamData> fetchTeams(SeasonKey season);

    List<MatchData> fetchMatches(SeasonKey season);

    List<PlayerSeasonData> fetchPlayers(SeasonKey season, long teamExternalId);

    List<PlayerMatchData> fetchMatchStatistics(long matchExternalId);
}
