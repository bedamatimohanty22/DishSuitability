package com.example.dish.exception;

/**
 * Thrown when the requested dish name is not among the accepted dishes.
 */
public class UnknownDishException extends RuntimeException {

    public UnknownDishException(String dishName) {
        super("Unknown dish: '" + dishName + "'. Accepted dishes are: Pancakes, Chicken, IceCream.");
    }
}
