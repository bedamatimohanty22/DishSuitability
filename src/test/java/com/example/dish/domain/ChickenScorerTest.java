package com.example.dish.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Chicken scoring")
class ChickenScorerTest {

    @ParameterizedTest(name = "hour={0} → score={1}")
    @CsvSource({
            // Dinner peak
            "17, 10",
            "20, 10",
            "21, 10",
            // Lunch peak
            "11, 8",
            "13, 8",
            "14, 8",
            // Afternoon gap & late night
            "15, 5",
            "16, 5",
            "22, 5",
            "23, 5",
            // Morning
            "6,  3",
            "9,  3",
            "10, 3",
            // Very early
            "0,  1",
            "4,  1",
            "5,  1",
    })
    void score_returnsExpected(int hour, int expected) {
        assertThat(Dish.CHICKEN.score(hour)).isEqualTo(expected);
    }
}
