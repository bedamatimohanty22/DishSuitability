package com.example.dish.domain;

/**
 * Pancakes are a classic breakfast food.
 *
 * <ul>
 *   <li>Peak (06:00–10:59) → 10</li>
 *   <li>Acceptable morning (05:00–05:59, 11:00–12:59) → 6</li>
 *   <li>Afternoon / early evening (13:00–19:59) → 3</li>
 *   <li>Night / very early (20:00–04:59) → 1</li>
 * </ul>
 */
class PancakesScorer implements ScoringStrategy {

    @Override
    public int score(int hourOfDay) {
        if (hourOfDay >= 6 && hourOfDay < 11) {
            return 10;
        }
        if ((hourOfDay >= 5 && hourOfDay < 6) || (hourOfDay >= 11 && hourOfDay < 13)) {
            return 6;
        }
        if (hourOfDay >= 13 && hourOfDay < 20) {
            return 3;
        }
        // 20–23 and 0–4
        return 1;
    }
}
