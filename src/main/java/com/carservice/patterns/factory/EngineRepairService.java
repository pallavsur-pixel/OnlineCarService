package com.carservice.patterns.factory;

import lombok.extern.slf4j.Slf4j;

/**
 * Factory Method Pattern - Concrete Product.
 * Represents an engine repair service.
 */
@Slf4j
public class EngineRepairService implements CarService {

    @Override
    public String getServiceName() {
        return "Engine Repair";
    }

    @Override
    public String getDescription() {
        return "Full engine diagnostics, component inspection, and repair of identified faults.";
    }

    @Override
    public double getBaseCost() {
        return 25000.0;
    }

    @Override
    public void execute() {
        log.info("Executing Engine Repair: running diagnostics, inspecting components, repairing faults.");
    }
}
