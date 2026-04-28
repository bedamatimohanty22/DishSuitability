package com.example.dish.service;

import com.example.dish.exception.UnknownDishException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("DishSuitabilityService")
class DishSuitabilityServiceTest {

    private final DishSuitabilityService service = new DishSuitabilityService();

    @ParameterizedTest(name = "{0} at {1} → score in [0,10]")
    @CsvSource({
            "Pancakes, 07:30",
            "Pancakes, 22:00",
            "Chicken,  12:00",
            "Chicken,  19:00",
            "IceCream, 14:00",
            "IceCream, 03:00",
    })
    void computeScore_returnsScoreInRange(String dish, String time) {
        int score = service.computeScore(time, dish);
        assertThat(score).isBetween(0, 10);
    }

    @Test
    @DisplayName("Pancakes at breakfast peak returns 10")
    void pancakes_breakfastPeak_returnsMaxScore() {
        assertThat(service.computeScore("08:00", "Pancakes")).isEqualTo(10);
    }

    @Test
    @DisplayName("Chicken at dinner peak returns 10")
    void chicken_dinnerPeak_returnsMaxScore() {
        assertThat(service.computeScore("19:00", "Chicken")).isEqualTo(10);
    }

    @Test
    @DisplayName("IceCream at afternoon peak returns 10")
    void iceCream_afternoonPeak_returnsMaxScore() {
        assertThat(service.computeScore("15:00", "IceCream")).isEqualTo(10);
    }

    @Test
    @DisplayName("Dish lookup is case-insensitive")
    void caseInsensitiveDishLookup() {
        assertThat(service.computeScore("08:00", "pancakes"))
                .isEqualTo(service.computeScore("08:00", "Pancakes"));
    }

    @Test
    @DisplayName("Unknown dish throws UnknownDishException")
    void unknownDish_throwsException() {
        assertThatThrownBy(() -> service.computeScore("12:00", "Pizza"))
                .isInstanceOf(UnknownDishException.class)
                .hasMessageContaining("Pizza");
    }

    @Test
    @DisplayName("Edge time 00:00 is handled correctly")
    void midnight_isHandled() {
        int score = service.computeScore("00:00", "Pancakes");
        assertThat(score).isBetween(0, 10);
    }

    @Test
    @DisplayName("Edge time 23:59 is handled correctly")
    void endOfDay_isHandled() {
        int score = service.computeScore("23:59", "Chicken");
        assertThat(score).isBetween(0, 10);
    }
}
