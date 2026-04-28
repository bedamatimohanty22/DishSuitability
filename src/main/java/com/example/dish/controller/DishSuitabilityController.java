package com.example.dish.controller;

import com.example.dish.model.DishSuitabilityRequest;
import com.example.dish.model.DishSuitabilityResponse;
import com.example.dish.service.DishSuitabilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the dish-suitability endpoint.
 *
 * <p>Input validation is handled declaratively via Jakarta Bean Validation.
 * Business logic lives in {@link DishSuitabilityService}.
 * Error handling lives in {@code GlobalExceptionHandler}.
 */
@RestController
public class DishSuitabilityController {

    private final DishSuitabilityService service;

    public DishSuitabilityController(DishSuitabilityService service) {
        this.service = service;
    }

    /**
     * POST /dish-suitability
     *
     * <p>Returns a suitability score (0–10) for the requested dish at the given time.
     */
    @PostMapping("/dish-suitability")
    public ResponseEntity<DishSuitabilityResponse> evaluate(
            @Valid @RequestBody DishSuitabilityRequest request) {

        int score = service.computeScore(request.time(), request.dish());
        return ResponseEntity.ok(new DishSuitabilityResponse(score));
    }
}
