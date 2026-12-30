package br.com.powerranking.team;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.model.TeamData;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    private long externalId;
    private String name;
    private String country;
    private String logoUrl;

    protected Team() {
    }

    public Team(DataSource source, long externalId) {
        this.source = source;
        this.externalId = externalId;
    }

    public void update(TeamData data) {
        this.name = data.name();
        this.country = data.country();
        this.logoUrl = data.logoUrl();
    }

    public Long getId() {
        return id;
    }

    public DataSource getSource() {
        return source;
    }

    public long getExternalId() {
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
