package br.com.powerranking.rating.formula;

import br.com.powerranking.rating.engine.FormulaParameters;
import java.time.Instant;

record FormulaResponse(
        String version,
        String name,
        boolean provisional,
        boolean active,
        Instant createdAt,
        FormulaParameters parameters) {

    static FormulaResponse from(RatingFormula formula) {
        return new FormulaResponse(
                formula.getVersion(),
                formula.getName(),
                formula.isProvisional(),
                formula.isActive(),
                formula.getCreatedAt(),
                formula.getParameters());
    }
}
