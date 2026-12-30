package br.com.powerranking.player;

import java.time.LocalDate;

public record PlayerResponse(
        Long id,
        String name,
        Position position,
        LocalDate birthDate,
        Integer heightCm,
        String country,
        String photoUrl) {

    public static PlayerResponse from(Player player) {
        return new PlayerResponse(
                player.getId(),
                player.getName(),
                player.getPosition(),
                player.getBirthDate(),
                player.getHeightCm(),
                player.getCountry(),
                player.getPhotoUrl());
    }
}
