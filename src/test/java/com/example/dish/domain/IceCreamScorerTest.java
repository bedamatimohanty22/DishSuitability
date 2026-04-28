package com.example.dish.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("IceCream scoring")
class IceCreamScorerTest {

    @ParameterizedTest(name = "hour={0} → score={1}")
    @CsvSource({
            // Peak afternoon
            "13, 10",
            "15, 10",
            "16, 10",
            // After-dinner dessert
            "19, 8",
            "21, 8",
            "22, 8",
            // Pre-dinner evening
            "17, 6",
            "18, 6",
            // Late night
            "23, 5",
            // Morning
            "7,  3",
            "10, 3",
            "12, 3",
            // Very early
            "0,  1",
            "3,  1",
            "6,  1",
    })
    void score_returnsExpected(int hour, int expected) {
        assertThat(Dish.ICE_CREAM.score(hour)).isEqualTo(expected);
    }
}
