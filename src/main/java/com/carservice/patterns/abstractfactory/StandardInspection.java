package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product A2 (Standard tier) */
@Slf4j
public class StandardInspection implements InspectionProduct {

    @Override
    public String getName() { return "Standard Inspection"; }

    @Override
    public String getDescription() {
        return "Comprehensive inspection including OBD diagnostics, brake check, suspension, and battery test.";
    }

    @Override
    public void perform() {
        log.info("Performing Standard Inspection: OBD diagnostics, brakes, suspension, battery.");
    }
}
