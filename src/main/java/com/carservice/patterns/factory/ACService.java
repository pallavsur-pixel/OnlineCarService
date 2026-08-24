package com.carservice.patterns.factory;

import lombok.extern.slf4j.Slf4j;

/**
 * Factory Method Pattern - Concrete Product.
 * Represents an air conditioning service.
 */
@Slf4j
public class ACService implements CarService {

    @Override
    public String getServiceName() {
        return "AC Service";
    }

    @Override
    public String getDescription() {
        return "AC system inspection, refrigerant recharge, filter cleaning, and cooling performance check.";
    }

    @Override
    public double getBaseCost() {
        return 5500.0;
    }

    @Override
    public void execute() {
        log.info("Executing AC Service: checking refrigerant levels, cleaning filters, testing cooling.");
    }
}
