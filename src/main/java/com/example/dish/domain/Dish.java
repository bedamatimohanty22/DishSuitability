package com.example.dish.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * Represents the accepted dishes, each paired with its own scoring strategy.
 *
 * <p>Adding a new dish means adding an enum constant with a {@link ScoringStrategy}.
 * No other classes need to change.
 */
public enum Dish {

    PANCAKES("Pancakes", new PancakesScorer()),
    CHICKEN("Chicken", new ChickenScorer()),
    ICE_CREAM("IceCream", new IceCreamScorer());

    private final String displayName;
    private final ScoringStrategy scoringStrategy;

    Dish(String displayName, ScoringStrategy scoringStrategy) {
        this.displayName = displayName;
        this.scoringStrategy = scoringStrategy;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int score(int hourOfDay) {
        return scoringStrategy.score(hourOfDay);
    }

    /**
     * Looks up a dish by its display name (case-insensitive).
     */
    public static Optional<Dish> fromDisplayName(String name) {
        return Arrays.stream(values())
                .filter(d -> d.displayName.equalsIgnoreCase(name))
                .findFirst();
    }
}
