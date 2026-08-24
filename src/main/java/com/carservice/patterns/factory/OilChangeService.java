package com.carservice.patterns.factory;

import lombok.extern.slf4j.Slf4j;

/**
 * Factory Method Pattern - Concrete Product.
 * Represents an oil change service.
 */
@Slf4j
public class OilChangeService implements CarService {

    @Override
    public String getServiceName() {
        return "Oil Change";
    }

    @Override
    public String getDescription() {
        return "Complete engine oil and oil filter replacement with multi-point inspection.";
    }

    @Override
    public double getBaseCost() {
        return 1500.0;
    }

    @Override
    public void execute() {
        log.info("Executing Oil Change service: draining old oil, replacing filter, filling new oil.");
    }
}
