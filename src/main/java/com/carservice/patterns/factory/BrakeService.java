package com.carservice.patterns.factory;

import lombok.extern.slf4j.Slf4j;

/**
 * Factory Method Pattern - Concrete Product.
 * Represents a brake service.
 */
@Slf4j
public class BrakeService implements CarService {

    @Override
    public String getServiceName() {
        return "Brake Service";
    }

    @Override
    public String getDescription() {
        return "Brake pad inspection and replacement, rotor check, and brake fluid top-up.";
    }

    @Override
    public double getBaseCost() {
        return 8000.0;
    }

    @Override
    public void execute() {
        log.info("Executing Brake Service: inspecting pads, rotors, calipers, and brake fluid.");
    }
}
