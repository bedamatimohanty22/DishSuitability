package com.example.dish.domain;

/**
 * Ice cream is a treat best enjoyed in the afternoon or as a dessert.
 *
 * <ul>
 *   <li>Sweet-spot afternoon (13:00–16:59) → 10</li>
 *   <li>After dinner dessert (19:00–22:59) → 8</li>
 *   <li>Late evening (23:00–23:59) → 5</li>
 *   <li>Morning (07:00–12:59) → 3</li>
 *   <li>Very early / night (00:00–06:59) → 1</li>
 *   <li>Evening before dinner (17:00–18:59) → 6</li>
 * </ul>
 */
class IceCreamScorer implements ScoringStrategy {

    @Override
    public int score(int hourOfDay) {
        if (hourOfDay >= 13 && hourOfDay < 17) {
            return 10;
        }
        if (hourOfDay >= 19 && hourOfDay < 23) {
            return 8;
        }
        if (hourOfDay >= 17 && hourOfDay < 19) {
            return 6;
        }
        if (hourOfDay == 23) {
            return 5;
        }
        if (hourOfDay >= 7) {
            return 3;
        }
        // 0–6
        return 1;
    }
}
