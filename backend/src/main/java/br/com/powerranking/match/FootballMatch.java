package br.com.powerranking.match;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.model.MatchData;
import br.com.powerranking.season.Season;
import br.com.powerranking.team.Team;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "match")
public class FootballMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    private long externalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team homeTeam;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team awayTeam;

    private Integer homeScore;
    private Integer awayScore;
    private String round;
    private Instant kickoffAt;

    @Enumerated(EnumType.STRING)
    private MatchStatus status;

    protected FootballMatch() {
    }

    public FootballMatch(DataSource source, long externalId, Season season) {
        this.source = source;
        this.externalId = externalId;
        this.season = season;
    }

    public void update(MatchData data, Team home, Team away) {
        this.homeTeam = home;
        this.awayTeam = away;
        this.homeScore = data.homeScore();
        this.awayScore = data.awayScore();
        this.round = data.round();
        this.kickoffAt = data.kickoffAt();
        this.status = data.status();
    }

    /** Só partidas encerradas e com placar informado contam para aproveitamento. */
    public boolean hasFinalScore() {
        return status == MatchStatus.FINISHED && homeScore != null && awayScore != null;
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

    public Season getSeason() {
        return season;
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public String getRound() {
        return round;
    }

    public Instant getKickoffAt() {
        return kickoffAt;
    }

    public MatchStatus getStatus() {
        return status;
    }
}
