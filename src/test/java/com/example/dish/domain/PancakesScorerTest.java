package com.example.dish.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Pancakes scoring")
class PancakesScorerTest {

    @ParameterizedTest(name = "hour={0} → score={1}")
    @CsvSource({
            // Peak breakfast window
            "6,  10",
            "8,  10",
            "10, 10",
            // Acceptable morning fringe
            "5,  6",
            "11, 6",
            "12, 6",
            // Afternoon / early evening
            "13, 3",
            "16, 3",
            "19, 3",
            // Night / very early
            "0,  1",
            "3,  1",
            "20, 1",
            "23, 1",
    })
    void score_returnsExpected(int hour, int expected) {
        assertThat(Dish.PANCAKES.score(hour)).isEqualTo(expected);
    }
}
