
package com.klu.service;

import org.springframework.stereotype.Service;

@Service
public class FareService {

    private static final double BASE_FARE = 50.0;
    private static final double PER_KILOMETER = 12.0;

    public double calculateFare(double distanceInKm) {

        if (distanceInKm <= 0) {
            throw new IllegalArgumentException(
                    "Distance must be greater than zero"
            );
        }

        return BASE_FARE + (distanceInKm * PER_KILOMETER);
    }
}
