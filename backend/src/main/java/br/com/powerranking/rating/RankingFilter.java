package br.com.powerranking.rating;

import br.com.powerranking.player.Position;

record RankingFilter(Position position, Long teamId, String name, boolean includeProvisional) {

    boolean hasName() {
        return name != null && !name.isBlank();
    }

    RankingFilter withoutName() {
        return new RankingFilter(position, teamId, null, includeProvisional);
    }
}
