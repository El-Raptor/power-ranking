package br.com.powerranking.statistics;

import br.com.powerranking.match.FootballMatch;
import br.com.powerranking.player.Player;
import br.com.powerranking.player.Position;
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
public class PlayerMatchStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private FootballMatch match;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Player player;

    /** Posição em que o jogador atuou nesta partida. */
    @Enumerated(EnumType.STRING)
    private Position position;

    @Embedded
    private StatLine stats;

    protected PlayerMatchStatistics() {
    }

    public PlayerMatchStatistics(
            FootballMatch match, Team team, Player player, Position position, StatLine stats) {
        this.match = match;
        this.team = team;
        this.player = player;
        this.position = position;
        this.stats = stats;
    }

    public FootballMatch getMatch() {
        return match;
    }

    public Team getTeam() {
        return team;
    }

    public Player getPlayer() {
        return player;
    }

    public Position getPosition() {
        return position;
    }

    public StatLine getStats() {
        return stats;
    }
}
