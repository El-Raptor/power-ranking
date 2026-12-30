package br.com.powerranking.collection;

import br.com.powerranking.collection.CollectionTracker.Outcome;
import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.SeasonKey;
import java.util.EnumSet;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Coleta o desempenho partida a partida. Por ser a etapa mais cara (uma requisição por jogo), vem por
 * último e avança um pouco a cada execução, até onde a cota permitir. Ao terminar, consolida a temporada.
 */
@Component
@Order(5)
class MatchStatisticsStep implements CollectionStep {

    private final CollectionTracker tracker;
    private final SeasonDataWriter writer;
    private final SeasonFinder seasons;
    private final FootballMatchRepository matches;
    private final SeasonConsolidator consolidator;

    MatchStatisticsStep(
            CollectionTracker tracker, SeasonDataWriter writer, SeasonFinder seasons,
            FootballMatchRepository matches, SeasonConsolidator consolidator) {
        this.tracker = tracker;
        this.writer = writer;
        this.seasons = seasons;
        this.matches = matches;
        this.consolidator = consolidator;
    }

    @Override
    public void execute(FootballDataProvider provider, SeasonKey key) {
        var season = seasons.require(provider.source(), key);
        if (!season.isMatchStatisticsAvailable()) {
            return; // A fonte só tem os totais desta temporada: cada consulta voltaria vazia.
        }
        var outcomes = EnumSet.noneOf(Outcome.class);
        for (var match : matches.findBySeasonIdAndStatusOrderByKickoffAtAscIdAsc(
                season.getId(), MatchStatus.FINISHED)) {
            long matchId = match.getExternalId();
            outcomes.add(tracker.collect(
                    CollectionUnit.ofItem(provider.source(), CollectionResource.MATCH_STATISTICS, key, matchId),
                    () -> provider.fetchMatchStatistics(matchId),
                    data -> writer.storeMatchStatistics(provider.source(), matchId, data),
                    data -> null));
        }

        boolean complete = !outcomes.isEmpty() && !outcomes.contains(Outcome.FAILED);
        if (complete && (outcomes.contains(Outcome.COLLECTED) || !season.isConsolidated())) {
            consolidator.consolidate(season.getId());
        }
    }
}
