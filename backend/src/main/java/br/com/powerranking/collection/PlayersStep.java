package br.com.powerranking.collection;

import br.com.powerranking.collection.CollectionTracker.Outcome;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.SeasonKey;
import br.com.powerranking.season.Season;
import br.com.powerranking.team.Team;
import br.com.powerranking.team.TeamRepository;
import java.util.EnumSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Coleta jogadores e o resumo da temporada, time a time, até que as partidas permitam consolidá-la. */
@Component
@Order(4)
class PlayersStep implements CollectionStep {

    private static final Logger log = LoggerFactory.getLogger(PlayersStep.class);

    private final CollectionTracker tracker;
    private final SeasonDataWriter writer;
    private final RefreshPolicy refresh;
    private final SeasonFinder seasons;
    private final TeamRepository teams;
    private final ApplicationEventPublisher events;

    PlayersStep(
            CollectionTracker tracker,
            SeasonDataWriter writer,
            RefreshPolicy refresh,
            SeasonFinder seasons,
            TeamRepository teams,
            ApplicationEventPublisher events) {
        this.tracker = tracker;
        this.writer = writer;
        this.refresh = refresh;
        this.seasons = seasons;
        this.teams = teams;
        this.events = events;
    }

    @Override
    public void execute(FootballDataProvider provider, SeasonKey key) {
        var season = seasons.require(provider.source(), key);
        if (season.isConsolidated()) {
            return; // As partidas já são a origem dos totais, com mais precisão que o resumo da fonte.
        }
        var outcomes = EnumSet.noneOf(Outcome.class);
        teams.findBySeason(season.getId()).forEach(team -> outcomes.add(collect(provider, key, season, team)));

        // Com elencos faltando, os percentis da posição seriam calculados sobre uma população parcial.
        if (outcomes.contains(Outcome.FAILED)) {
            log.warn("Temporada {} com times pendentes: ratings não recalculados", key);
        } else if (outcomes.contains(Outcome.COLLECTED)) {
            writer.markStatisticsUpdated(season.getId());
            events.publishEvent(new SeasonStatisticsCollected(season.getId()));
        }
    }

    private Outcome collect(FootballDataProvider provider, SeasonKey key, Season season, Team team) {
        long teamId = team.getExternalId();
        return tracker.collect(
                CollectionUnit.ofItem(provider.source(), CollectionResource.PLAYERS, key, teamId),
                () -> provider.fetchPlayers(key, teamId),
                data -> writer.storePlayers(provider.source(), key, teamId, data),
                data -> refresh.nextCollection(season.getEndDate()));
    }
}
