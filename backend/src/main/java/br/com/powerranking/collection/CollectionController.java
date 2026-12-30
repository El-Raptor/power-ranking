package br.com.powerranking.collection;

import br.com.powerranking.collection.CollectionProperties.CollectionTarget;
import br.com.powerranking.infrastructure.error.ConflictException;
import br.com.powerranking.match.FootballMatchRepository;
import br.com.powerranking.match.MatchStatus;
import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.ProviderRegistry;
import br.com.powerranking.season.Season;
import br.com.powerranking.season.SeasonRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/collections")
class CollectionController {

    record CollectionOverview(boolean running, List<TargetStatus> targets) {
    }

    /** Totais zerados significam que a lista de times ou o calendário ainda não foi coletado. */
    record TargetStatus(
            DataSource source, String name, int year, TargetAvailability availability, long teams, long finishedMatches,
            boolean matchStatisticsAvailable, List<CollectionSummary> resources) {
    }

    private final CollectionLauncher launcher;
    private final CollectionProperties properties;
    private final ProviderRegistry providers;
    private final CollectionStateRepository states;
    private final SeasonRepository seasons;
    private final FootballMatchRepository matches;

    CollectionController(
            CollectionLauncher launcher,
            CollectionProperties properties,
            ProviderRegistry providers,
            CollectionStateRepository states,
            SeasonRepository seasons,
            FootballMatchRepository matches) {
        this.launcher = launcher;
        this.properties = properties;
        this.providers = providers;
        this.states = states;
        this.seasons = seasons;
        this.matches = matches;
    }

    @GetMapping
    CollectionOverview status() {
        return new CollectionOverview(
                launcher.isRunning(), properties.targets().stream().map(this::statusOf).toList());
    }

    /** Inicia a coleta do que estiver pendente, respeitando intervalos e cotas. */
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void start() {
        if (!launcher.launch()) {
            throw new ConflictException("Já existe uma coleta em andamento");
        }
    }

    private TargetAvailability availabilityOf(CollectionTarget target) {
        return providers.find(target.source())
                .map(provider -> provider.covers(target.seasonKey())
                        ? TargetAvailability.AVAILABLE
                        : TargetAvailability.SEASON_NOT_COVERED)
                .orElse(TargetAvailability.SOURCE_DISABLED);
    }

    private TargetStatus statusOf(CollectionTarget target) {
        var season = seasons.findByCompetitionSourceAndCompetitionExternalIdAndYear(
                target.source(), target.competition(), target.season());
        return new TargetStatus(
                target.source(),
                target.name(),
                target.season(),
                availabilityOf(target),
                season.map(found -> seasons.countTeams(found.getId())).orElse(0L),
                season.map(found -> matches.countBySeasonIdAndStatus(found.getId(), MatchStatus.FINISHED)).orElse(0L),
                season.map(Season::isMatchStatisticsAvailable).orElse(true),
                states.summarize(target.source(), target.seasonKey().toString()).stream()
                        .sorted(Comparator.comparing(CollectionSummary::resource))
                        .toList());
    }
}
