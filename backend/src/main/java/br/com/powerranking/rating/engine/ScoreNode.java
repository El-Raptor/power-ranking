package br.com.powerranking.rating.engine;

import java.util.List;
import java.util.OptionalDouble;

/**
 * Nó da árvore que explica um rating: cada pontuação é a média ponderada dos filhos.
 *
 * @param rawValue valor original antes da normalização, quando existir
 * @param score pontuação de 0 a 100
 * @param weight peso configurado na fórmula em relação aos irmãos
 */
public record ScoreNode(String name, Double rawValue, double score, double weight, List<ScoreNode> children) {

    /** Média ponderada dos itens presentes; ausentes não entram nem no numerador nem no denominador. */
    public static OptionalDouble weightedMean(List<ScoreNode> nodes) {
        double totalWeight = totalWeight(nodes);
        if (totalWeight == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(nodes.stream().mapToDouble(node -> node.score * node.weight).sum() / totalWeight);
    }

    /** Pontos que o nó acrescenta à pontuação do pai, dados os irmãos presentes. */
    public double contributionAmong(List<ScoreNode> siblings) {
        double totalWeight = totalWeight(siblings);
        return totalWeight == 0 ? 0 : score * weight / totalWeight;
    }

    private static double totalWeight(List<ScoreNode> nodes) {
        return nodes.stream().mapToDouble(ScoreNode::weight).sum();
    }
}
