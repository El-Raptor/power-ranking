package br.com.powerranking.collection;

import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.SeasonKey;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
class MatchesStep implements CollectionStep {

    private final CollectionTracker tracker;
    private final SeasonDataWriter writer;
    private final RefreshPolicy refresh;
    private final SeasonFinder seasons;

    MatchesStep(CollectionTracker tracker, SeasonDataWriter writer, RefreshPolicy refresh, SeasonFinder seasons) {
        this.tracker = tracker;
        this.writer = writer;
        this.refresh = refresh;
        this.seasons = seasons;
    }

    @Override
    public void execute(FootballDataProvider provider, SeasonKey key) {
        var season = seasons.require(provider.source(), key);
        tracker.collect(
                CollectionUnit.ofSeason(provider.source(), CollectionResource.MATCHES, key),
                () -> provider.fetchMatches(key),
                data -> writer.storeMatches(provider.source(), key, data),
                data -> refresh.nextCollection(season.getEndDate()));
    }
}
