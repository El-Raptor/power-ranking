package br.com.powerranking.rating.formula;

import br.com.powerranking.rating.engine.FormulaParameters;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegisterFormulaRequest(
        @NotBlank
        @Size(max = 30)
        @Pattern(regexp = "\\d+\\.\\d+\\.\\d+", message = "deve seguir o SemVer (ex.: 1.0.0)")
        String version,
        @NotBlank @Size(max = 150) String name,
        boolean provisional,
        @NotNull FormulaParameters parameters) {
}
