package br.com.powerranking.statistics;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StatLineTest {

    @Test
    void addsCountsAndWeighsTheRatingByMinutes() {
        var total = line(90, 1, 6.0).plus(line(270, 2, 8.0));

        assertThat(total.minutes()).isEqualTo(360);
        assertThat(total.goals()).isEqualTo(3);
        assertThat(total.sourceRating()).isEqualTo(7.5);
    }

    @Test
    void preservesMissingInformation() {
        assertThat(line(90, null, null).plus(line(90, null, null)).goals()).isNull();
        assertThat(line(90, null, null).plus(line(90, 2, 7.0)).goals()).isEqualTo(2);
    }

    private static StatLine line(int minutes, Integer goals, Double rating) {
        return new StatLine(minutes, goals, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, rating);
    }
}
