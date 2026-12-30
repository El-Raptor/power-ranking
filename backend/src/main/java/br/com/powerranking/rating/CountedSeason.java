package br.com.powerranking.rating;

import br.com.powerranking.season.Season;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

/** Temporada considerada em um cálculo e a força, de 0 a 1, atribuída à sua competição. */
@Embeddable
record CountedSeason(@ManyToOne(fetch = FetchType.LAZY, optional = false) Season season, double strength) {
}
