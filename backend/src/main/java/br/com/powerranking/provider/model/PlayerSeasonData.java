package br.com.powerranking.provider.model;

import br.com.powerranking.statistics.StatLine;

public record PlayerSeasonData(PlayerData player, int appearances, StatLine stats) {
}
