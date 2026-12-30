package br.com.powerranking.rating.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class StatisticTest {

    @Test
    void convertsCountsToNinetyMinutes() {
        assertThat(Statistic.GOALS_PER_90.extract(StatLines.of(180, 3, null, null))).hasValue(1.5);
    }

    @Test
    void keepsMissingInformationAbsentInsteadOfZero() {
        assertThat(Statistic.GOALS_PER_90.extract(StatLines.of(180, null, null, null))).isEmpty();
        assertThat(Statistic.GOALS_PER_90.extract(StatLines.of(180, 0, null, null))).hasValue(0);
    }

    @Test
    void ignoresTheMinutesOfCompetitionsWithoutTheStatistic() {
        var covered = StatLines.of(900, 5, 20, 7.0);
        var uncovered = StatLines.of(900, 5, null, null);

        assertThat(Statistic.GOALS_PER_90.extract(List.of(covered, uncovered))).hasValue(0.5);
        assertThat(Statistic.TACKLES_PER_90.extract(List.of(covered, uncovered))).hasValue(2);
        assertThat(Statistic.MATCH_RATING.extract(List.of(covered, uncovered))).hasValue(7);
        assertThat(Statistic.TACKLES_PER_90.extract(List.of(uncovered))).isEmpty();
    }

    @Test
    void hasNoRateWithoutAttempts() {
        assertThat(Statistic.SAVE_RATE.extract(StatLines.goalkeeper(90, 0, 0))).isEmpty();
        assertThat(Statistic.SAVE_RATE.extract(StatLines.goalkeeper(90, 3, 1))).hasValue(0.75);
    }
}
