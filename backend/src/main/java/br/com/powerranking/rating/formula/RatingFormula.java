package br.com.powerranking.rating.formula;

import br.com.powerranking.rating.engine.FormulaParameters;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;
import org.hibernate.annotations.ColumnTransformer;

/** Versão imutável da fórmula: só a marcação de ativa muda depois de cadastrada. */
@Entity
public class RatingFormula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String version;
    private String name;

    @Convert(converter = FormulaParametersConverter.class)
    @Column(name = "parameters_json", columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private FormulaParameters parameters;

    private boolean provisional;
    private boolean active;
    private Instant createdAt;

    protected RatingFormula() {
    }

    RatingFormula(
            String version, String name, FormulaParameters parameters, boolean provisional, Instant createdAt) {
        this.version = version;
        this.name = name;
        this.parameters = parameters;
        this.provisional = provisional;
        this.active = true;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getVersion() {
        return version;
    }

    public String getName() {
        return name;
    }

    public FormulaParameters getParameters() {
        return parameters;
    }

    public boolean isProvisional() {
        return provisional;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
