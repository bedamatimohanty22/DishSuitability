package com.example.dish.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Incoming request body for POST /dish-suitability.
 */
public record DishSuitabilityRequest(

        @NotBlank(message = "time must not be blank")
        @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$",
                 message = "time must be in HH:mm format (00:00–23:59)")
        String time,

        @NotBlank(message = "dish must not be blank")
        String dish
) {}
