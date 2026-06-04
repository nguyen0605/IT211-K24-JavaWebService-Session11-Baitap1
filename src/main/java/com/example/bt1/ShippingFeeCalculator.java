package com.example.bt1;

public class ShippingFeeCalculator {

    public double calculateFee(double weightKg, double distanceKm) {
        if (weightKg <= 0 || distanceKm <= 0) {
            throw new IllegalArgumentException("Weight and distance must be positive");
        }

        double weightFee;
        if (weightKg <= 1) {
            weightFee = 50_000;
        } else {
            weightFee = 50_000 + (Math.ceil(weightKg - 1) * 10_000);
        }

        double distanceFee = calculateDistanceFee(distanceKm);
        return weightFee + distanceFee;
    }

    private double calculateDistanceFee(double distanceKm) {
        if (distanceKm < 10) {
            return 0;
        }
        if (distanceKm < 50) {
            return (distanceKm - 10) * 5_000;
        }
        return (50 - 10) * 5_000 + (distanceKm - 50) * 4_000;
    }
}
