package br.com.powerranking.rating.engine;

public record RatingResult(RatingInput input, double rating, boolean provisional, ScoreNode breakdown) {
}
