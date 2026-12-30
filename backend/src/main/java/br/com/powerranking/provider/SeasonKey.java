package br.com.powerranking.provider;

/** Identifica uma temporada na fonte externa. */
public record SeasonKey(long competitionExternalId, int year) {

    @Override
    public String toString() {
        return competitionExternalId + ":" + year;
    }
}
