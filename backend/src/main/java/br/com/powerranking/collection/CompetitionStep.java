package br.com.powerranking.collection;

import br.com.powerranking.provider.FootballDataProvider;
import br.com.powerranking.provider.SeasonKey;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
class CompetitionStep implements CollectionStep {

    private final CollectionTracker tracker;
    private final SeasonDataWriter writer;
    private final RefreshPolicy refresh;

    CompetitionStep(CollectionTracker tracker, SeasonDataWriter writer, RefreshPolicy refresh) {
        this.tracker = tracker;
        this.writer = writer;
        this.refresh = refresh;
    }

    @Override
    public void execute(FootballDataProvider provider, SeasonKey season) {
        tracker.collect(
                CollectionUnit.ofSeason(provider.source(), CollectionResource.COMPETITION, season),
                () -> provider.fetchCompetition(season),
                data -> writer.storeCompetition(provider.source(), season, data),
                data -> refresh.nextCollection(data.season().endDate()));
    }
}
