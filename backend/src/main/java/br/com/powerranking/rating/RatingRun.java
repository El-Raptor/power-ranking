package br.com.powerranking.rating;

import br.com.powerranking.rating.formula.RatingFormula;
import br.com.powerranking.season.Season;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Uma execução do cálculo para uma temporada. */
@Entity
public class RatingRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private RatingFormula formula;

    private Instant calculatedAt;

    /** Falso quando os totais ainda vinham do resumo da fonte, sujeito a lacunas. */
    private boolean consolidatedData;

    @ElementCollection
    @CollectionTable(name = "rating_run_season", joinColumns = @JoinColumn(name = "run_id"))
    private List<CountedSeason> countedSeasons = new ArrayList<>();

    protected RatingRun() {
    }

    RatingRun(Season season, RatingFormula formula, List<CountedSeason> countedSeasons, Instant calculatedAt) {
        this.season = season;
        this.formula = formula;
        this.calculatedAt = calculatedAt;
        this.countedSeasons.addAll(countedSeasons);
        this.consolidatedData = countedSeasons.stream().allMatch(counted -> counted.season().isConsolidated());
    }

    public Long getId() {
        return id;
    }

    public Season getSeason() {
        return season;
    }

    public RatingFormula getFormula() {
        return formula;
    }

    public Instant getCalculatedAt() {
        return calculatedAt;
    }

    List<CountedSeason> getCountedSeasons() {
        return List.copyOf(countedSeasons);
    }

    public boolean isConsolidatedData() {
        return consolidatedData;
    }
}
