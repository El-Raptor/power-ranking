package br.com.powerranking.provider.model;

import br.com.powerranking.statistics.StatLine;

/** O perfil vem resumido: serve para criar um jogador desconhecido, não para atualizar um existente. */
public record PlayerMatchData(PlayerData player, long teamExternalId, StatLine stats) {
}
