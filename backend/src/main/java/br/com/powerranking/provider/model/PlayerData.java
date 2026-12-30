package br.com.powerranking.provider.model;

import br.com.powerranking.player.Position;
import java.time.LocalDate;

public record PlayerData(
        long externalId,
        String name,
        Position position,
        LocalDate birthDate,
        Integer heightCm,
        String country,
        String photoUrl) {
}
