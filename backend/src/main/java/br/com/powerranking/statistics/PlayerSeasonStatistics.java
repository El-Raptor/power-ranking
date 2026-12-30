package br.com.powerranking.statistics;

import br.com.powerranking.player.Player;
import br.com.powerranking.player.Position;
import br.com.powerranking.season.Season;
import br.com.powerranking.team.Team;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class PlayerSeasonStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Player player;

    @Enumerated(EnumType.STRING)
    private Position position;

    private int appearances;

    @Embedded
    private StatLine stats;

    protected PlayerSeasonStatistics() {
    }

    public PlayerSeasonStatistics(Season season, Team team, Player player) {
        this.season = season;
        this.team = team;
        this.player = player;
    }

    public void update(Position position, int appearances, StatLine stats) {
        this.position = position;
        this.appearances = appearances;
        this.stats = stats;
    }

    public Team getTeam() {
        return team;
    }

    public Season getSeason() {
        return season;
    }

    public Player getPlayer() {
        return player;
    }

    public Position getPosition() {
        return position;
    }

    public int getAppearances() {
        return appearances;
    }

    public StatLine getStats() {
        return stats;
    }
}
