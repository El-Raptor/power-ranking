package br.com.powerranking.rating.engine;

import br.com.powerranking.provider.DataSource;

/**
 * Competição que conta no ranking geral.
 *
 * @param strength de 0 (exclusivo) a 1; multiplica o rating na proporção dos minutos jogados nela
 */
public record CompetitionStrength(DataSource source, long externalId, String name, double strength) {
}
