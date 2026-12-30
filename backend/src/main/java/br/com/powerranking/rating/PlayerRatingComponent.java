package br.com.powerranking.rating;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Parcela do rating. {@code parent} nulo indica um componente de primeiro nível. */
@Entity
public class PlayerRatingComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PlayerPowerRating rating;

    private String parent;
    private String component;
    private Double rawValue;
    private double normalizedValue;
    private double weight;
    private double weightedValue;

    protected PlayerRatingComponent() {
    }

    PlayerRatingComponent(
            PlayerPowerRating rating, String parent, String component, Double rawValue, double normalizedValue,
            double weight, double weightedValue) {
        this.rating = rating;
        this.parent = parent;
        this.component = component;
        this.rawValue = rawValue;
        this.normalizedValue = normalizedValue;
        this.weight = weight;
        this.weightedValue = weightedValue;
    }

    public String getParent() {
        return parent;
    }

    public String getComponent() {
        return component;
    }

    public Double getRawValue() {
        return rawValue;
    }

    public double getNormalizedValue() {
        return normalizedValue;
    }

    public double getWeight() {
        return weight;
    }

    public double getWeightedValue() {
        return weightedValue;
    }
}
