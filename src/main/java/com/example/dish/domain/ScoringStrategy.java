package com.example.dish.domain;

/**
 * Strategy interface for computing a dish's suitability score (0–10)
 * given the hour of day (0–23).
 *
 * <p>Implement this interface to add scoring logic for new dishes.
 */
@FunctionalInterface
public interface ScoringStrategy {

    /**
     * @param hourOfDay hour in 24-hour format (0–23)
     * @return integer score in the range [0, 10]
     */
    int score(int hourOfDay);
}
