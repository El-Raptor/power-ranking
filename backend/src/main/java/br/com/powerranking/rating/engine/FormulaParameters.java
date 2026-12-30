package br.com.powerranking.rating.engine;

import br.com.powerranking.player.Position;
import br.com.powerranking.provider.DataSource;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Parâmetros de uma versão da fórmula. Todo peso e limite usado no cálculo vem daqui.
 *
 * @param scale valor máximo do rating final
 * @param minimumMinutes abaixo disso o jogador é inelegível e não recebe rating
 * @param eligibleMinutes abaixo disso o rating é provisório e não influencia a normalização
 * @param fullSampleMinutes minutos a partir dos quais o desempenho vale integralmente
 * @param attributes composição de cada atributo a partir das estatísticas
 * @param positions pesos aplicáveis a cada posição
 * @param competitions competições que contam no ranking geral; opcional, para aceitar versões sem ele
 */
public record FormulaParameters(
        double scale,
        int minimumMinutes,
        int eligibleMinutes,
        int fullSampleMinutes,
        Map<ComponentType, Double> componentWeights,
        Map<String, Map<Statistic, Double>> attributes,
        Map<Position, PositionWeights> positions,
        List<CompetitionStrength> competitions) {

    public record PositionWeights(Map<String, Double> attributes, Map<Statistic, Double> performance) {
    }

    public FormulaParameters {
        require(scale > 0, "scale deve ser maior que zero");
        require(minimumMinutes > 0, "minimumMinutes deve ser maior que zero");
        require(eligibleMinutes >= minimumMinutes, "eligibleMinutes deve ser maior ou igual a minimumMinutes");
        require(fullSampleMinutes > 0, "fullSampleMinutes deve ser maior que zero");
        requireWeights(componentWeights, "componentWeights");
        require(attributes != null && !attributes.isEmpty(), "attributes é obrigatório");
        attributes.forEach((name, weights) -> requireWeights(weights, "attributes." + name));
        for (var position : Position.values()) {
            var weights = positions == null ? null : positions.get(position);
            require(weights != null, "positions." + position + " é obrigatório");
            requireWeights(weights.attributes(), "positions." + position + ".attributes");
            requireWeights(weights.performance(), "positions." + position + ".performance");
            require(attributes.keySet().containsAll(weights.attributes().keySet()),
                    "positions." + position + " usa atributo não definido em attributes");
        }
        competitions = competitions == null ? List.of() : List.copyOf(competitions);
        for (var competition : competitions) {
            require(competition.source() != null, "competitions.source é obrigatório");
            require(competition.strength() > 0 && competition.strength() <= 1,
                    "competitions.strength deve ser maior que 0 e no máximo 1");
        }
        require(competitions.stream().map(FormulaParameters::identityOf).distinct().count() == competitions.size(),
                "competitions não aceita competição repetida");
    }

    /** Vazio quando a competição não conta no ranking geral. */
    public OptionalDouble strengthOf(DataSource source, Long externalId) {
        return competitions.stream()
                .filter(competition -> identityOf(competition).equals(Arrays.asList(source, externalId)))
                .mapToDouble(CompetitionStrength::strength)
                .findFirst();
    }

    private static List<Object> identityOf(CompetitionStrength competition) {
        return List.of(competition.source(), competition.externalId());
    }

    private static void requireWeights(Map<?, Double> weights, String field) {
        require(weights != null && !weights.isEmpty(), field + " é obrigatório");
        Collection<Double> values = weights.values();
        require(values.stream().allMatch(weight -> weight != null && Double.isFinite(weight) && weight >= 0),
                field + " não aceita pesos nulos ou negativos");
        require(values.stream().anyMatch(weight -> weight > 0), field + " precisa de ao menos um peso positivo");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
