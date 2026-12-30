package br.com.powerranking.rating.engine;

import br.com.powerranking.player.Position;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Converte o valor bruto de uma estatística no percentil (0 a 100) entre jogadores elegíveis da
 * mesma posição. Empates recebem o percentil médio.
 */
class StatisticNormalizer {

    private final Map<Position, Map<Statistic, double[]>> samples = new EnumMap<>(Position.class);

    StatisticNormalizer(Collection<RatingInput> cohort) {
        for (var position : Position.values()) {
            var peers = cohort.stream().filter(input -> input.position() == position).toList();
            samples.put(position, sampleOf(peers));
        }
    }

    private static Map<Statistic, double[]> sampleOf(List<RatingInput> peers) {
        var sample = new EnumMap<Statistic, double[]>(Statistic.class);
        for (var statistic : Statistic.values()) {
            sample.put(statistic, peers.stream()
                    .map(peer -> statistic.extract(peer.lines()))
                    .filter(OptionalDouble::isPresent)
                    .mapToDouble(OptionalDouble::getAsDouble)
                    .sorted()
                    .toArray());
        }
        return sample;
    }

    OptionalDouble normalize(Position position, Statistic statistic, double value) {
        double[] sample = samples.get(position).get(statistic);
        if (sample.length == 0) {
            return OptionalDouble.empty();
        }
        int below = 0;
        int equal = 0;
        for (double other : sample) {
            if (other < value) {
                below++;
            } else if (other == value) {
                equal++;
            }
        }
        double percentile = (below + equal / 2.0) / sample.length * 100;
        return OptionalDouble.of(statistic.lowerIsBetter() ? 100 - percentile : percentile);
    }
}
