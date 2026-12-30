package br.com.powerranking.competition;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.model.CompetitionData;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Competition {

    private static final String COMBINED_NAME = "Ranking geral";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    @Enumerated(EnumType.STRING)
    private CompetitionType type = CompetitionType.LEAGUE;

    /** Nulo no ranking geral, que não existe na fonte. */
    private Long externalId;

    private String name;
    private String country;
    private String logoUrl;

    protected Competition() {
    }

    public Competition(DataSource source, long externalId) {
        this.source = source;
        this.externalId = externalId;
    }

    public static Competition combined(DataSource source) {
        var competition = new Competition();
        competition.source = source;
        competition.type = CompetitionType.COMBINED;
        competition.name = COMBINED_NAME;
        return competition;
    }

    public void update(CompetitionData data) {
        this.name = data.name();
        this.type = data.type();
        this.country = data.country();
        this.logoUrl = data.logoUrl();
    }

    public Long getId() {
        return id;
    }

    public DataSource getSource() {
        return source;
    }

    public CompetitionType getType() {
        return type;
    }

    public Long getExternalId() {
        return externalId;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getLogoUrl() {
        return logoUrl;
    }
}
