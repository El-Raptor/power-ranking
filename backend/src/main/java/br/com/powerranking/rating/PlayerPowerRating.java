package br.com.powerranking.rating;

import br.com.powerranking.player.Player;
import br.com.powerranking.player.Position;
import br.com.powerranking.team.Team;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.util.ArrayList;
import java.util.List;

@Entity
public class PlayerPowerRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private RatingRun run;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Player player;

    /** Time em que o jogador mais atuou na temporada. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Team team;

    @Enumerated(EnumType.STRING)
    private Position position;

    private int minutes;
    private double rating;
    private boolean provisional;
    private double competitionFactor;

    @OneToMany(mappedBy = "rating", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<PlayerRatingComponent> components = new ArrayList<>();

    protected PlayerPowerRating() {
    }

    PlayerPowerRating(
            RatingRun run, Player player, Team team, Position position, int minutes, double rating,
            boolean provisional, double competitionFactor) {
        this.run = run;
        this.player = player;
        this.team = team;
        this.position = position;
        this.minutes = minutes;
        this.rating = rating;
        this.provisional = provisional;
        this.competitionFactor = competitionFactor;
    }

    void addComponent(PlayerRatingComponent component) {
        components.add(component);
    }

    public Long getId() {
        return id;
    }

    public RatingRun getRun() {
        return run;
    }

    public Player getPlayer() {
        return player;
    }

    public Team getTeam() {
        return team;
    }

    public Position getPosition() {
        return position;
    }

    public int getMinutes() {
        return minutes;
    }

    public double getRating() {
        return rating;
    }

    public boolean isProvisional() {
        return provisional;
    }

    /** Força média das competições, já aplicada ao rating. */
    public double getCompetitionFactor() {
        return competitionFactor;
    }

    public List<PlayerRatingComponent> getComponents() {
        return List.copyOf(components);
    }
}
