package br.com.powerranking.rating;

import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

final class RatingSpecifications {

    private RatingSpecifications() {
    }

    static Specification<PlayerPowerRating> matching(RatingRun run, RankingFilter filter) {
        Specification<PlayerPowerRating> specification = equalTo("run", run);
        if (filter.position() != null) {
            specification = specification.and(equalTo("position", filter.position()));
        }
        if (filter.teamId() != null) {
            specification = specification.and(
                    (root, query, builder) -> builder.equal(root.get("team").get("id"), filter.teamId()));
        }
        if (!filter.includeProvisional()) {
            specification = specification.and(equalTo("provisional", false));
        }
        if (filter.hasName()) {
            specification = specification.and(nameContains(filter.name().trim()));
        }
        return specification;
    }

    /** Mesmo critério de desempate do ranking: rating, minutos e, por fim, id. */
    static Specification<PlayerPowerRating> rankedAbove(PlayerPowerRating reference) {
        return (root, query, builder) -> {
            var sameRating = builder.equal(root.get("rating"), reference.getRating());
            var sameMinutes = builder.equal(root.get("minutes"), reference.getMinutes());
            return builder.or(
                    builder.greaterThan(root.get("rating"), reference.getRating()),
                    builder.and(sameRating, builder.greaterThan(root.get("minutes"), reference.getMinutes())),
                    builder.and(sameRating, sameMinutes, builder.lessThan(root.get("id"), reference.getId())));
        };
    }

    private static Specification<PlayerPowerRating> equalTo(String attribute, Object value) {
        return (root, query, builder) -> builder.equal(root.get(attribute), value);
    }

    private static Specification<PlayerPowerRating> nameContains(String text) {
        var pattern = "%" + text.toLowerCase(Locale.ROOT).replaceAll("([\\\\%_])", "\\\\$1") + "%";
        return (root, query, builder) ->
                builder.like(builder.lower(root.get("player").get("name")), pattern, '\\');
    }
}
