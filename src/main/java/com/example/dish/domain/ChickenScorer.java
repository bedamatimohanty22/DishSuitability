package com.example.dish.domain;

/**
 * Chicken is a versatile protein suited to lunch and dinner.
 *
 * <ul>
 *   <li>Lunch peak (11:00–14:59) → 8</li>
 *   <li>Dinner peak (17:00–21:59) → 10</li>
 *   <li>Late dinner (22:00–23:59) → 5</li>
 *   <li>Morning (06:00–10:59) → 3</li>
 *   <li>Very early / night (00:00–05:59) → 1</li>
 * </ul>
 */
class ChickenScorer implements ScoringStrategy {

    @Override
    public int score(int hourOfDay) {
        if (hourOfDay >= 17 && hourOfDay < 22) {
            return 10;
        }
        if (hourOfDay >= 11 && hourOfDay < 15) {
            return 8;
        }
        if (hourOfDay >= 15 && hourOfDay < 17) {
            return 5;
        }
        if (hourOfDay >= 22) {
            return 5;
        }
        if (hourOfDay >= 6) {
            return 3;
        }
        // 0–5
        return 1;
    }
}
