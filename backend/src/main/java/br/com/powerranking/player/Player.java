package br.com.powerranking.player;

import br.com.powerranking.provider.DataSource;
import br.com.powerranking.provider.model.PlayerData;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private DataSource source;

    private long externalId;
    private String name;

    @Enumerated(EnumType.STRING)
    private Position position;

    private LocalDate birthDate;
    private Integer heightCm;
    private String country;
    private String photoUrl;

    protected Player() {
    }

    public Player(DataSource source, long externalId) {
        this.source = source;
        this.externalId = externalId;
    }

    public void update(PlayerData data) {
        this.name = data.name();
        this.position = data.position();
        this.birthDate = data.birthDate();
        this.heightCm = data.heightCm();
        this.country = data.country();
        this.photoUrl = data.photoUrl();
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

    public Position getPosition() {
        return position;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Integer getHeightCm() {
        return heightCm;
    }

    public String getCountry() {
        return country;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }
}
