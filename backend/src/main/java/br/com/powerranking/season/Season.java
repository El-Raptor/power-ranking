package br.com.powerranking.season;

import br.com.powerranking.competition.Competition;
import br.com.powerranking.provider.model.SeasonData;
import br.com.powerranking.team.Team;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Season {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Competition competition;

    private int year;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean consolidated;
    private boolean matchStatisticsAvailable = true;
    private Instant statisticsUpdatedAt;

    @ManyToMany
    @JoinTable(
            name = "season_team",
            joinColumns = @JoinColumn(name = "season_id"),
            inverseJoinColumns = @JoinColumn(name = "team_id"))
    private Set<Team> teams = new HashSet<>();

    protected Season() {
    }

    public Season(Competition competition, int year) {
        this.competition = competition;
        this.year = year;
        this.name = String.valueOf(year);
    }

    public void update(SeasonData data) {
        this.name = data.name();
        this.startDate = data.startDate();
        this.endDate = data.endDate();
        this.matchStatisticsAvailable = data.matchStatisticsAvailable();
    }

    public void registerTeams(Collection<Team> participants) {
        teams.addAll(participants);
    }

    /** Registra que as estatísticas de todos os times estão completas. */
    public void markStatisticsUpdated(Instant moment) {
        statisticsUpdatedAt = moment;
    }

    public void markConsolidated(Instant moment) {
        consolidated = true;
        markStatisticsUpdated(moment);
    }

    /** Falso quando a fonte só oferece os totais da temporada, sem o desempenho em cada partida. */
    public boolean isMatchStatisticsAvailable() {
        return matchStatisticsAvailable;
    }

    /** Nulo enquanto houver elencos por coletar. */
    public Instant getStatisticsUpdatedAt() {
        return statisticsUpdatedAt;
    }

    /** Verdadeiro quando os totais da temporada foram calculados a partir das partidas. */
    public boolean isConsolidated() {
        return consolidated;
    }

    public Long getId() {
        return id;
    }

    public Competition getCompetition() {
        return competition;
    }

    public int getYear() {
        return year;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Set<Team> getTeams() {
        return Set.copyOf(teams);
    }
}
