package com.example.dish.service;

import com.example.dish.domain.Dish;
import com.example.dish.exception.UnknownDishException;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Orchestrates dish-suitability scoring.
 *
 * <p>Responsibilities:
 * <ol>
 *   <li>Parse the validated time string into an hour-of-day value.</li>
 *   <li>Resolve the dish name to a {@link Dish} enum constant.</li>
 *   <li>Delegate scoring to the domain object.</li>
 * </ol>
 */
@Service
public class DishSuitabilityService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Computes the suitability score for the given dish at the given time.
     *
     * @param time raw time string in HH:mm format (already validated by controller)
     * @param dishName display name of the dish
     * @return integer score 0–10
     * @throws UnknownDishException if dishName is not an accepted dish
     */
    public int computeScore(String time, String dishName) {
        int hour = parseHour(time);

        Dish dish = Dish.fromDisplayName(dishName)
                .orElseThrow(() -> new UnknownDishException(dishName));

        return dish.score(hour);
    }

    private int parseHour(String time) {
        // Pattern validation already ran in the controller; this is a safeguard.
        try {
            return LocalTime.parse(time, TIME_FORMATTER).getHour();
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Cannot parse time: " + time, e);
        }
    }
}
