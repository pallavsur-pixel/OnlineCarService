package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product A1 (Basic tier) */
@Slf4j
public class BasicInspection implements InspectionProduct {

    @Override
    public String getName() { return "Basic Inspection"; }

    @Override
    public String getDescription() {
        return "Visual inspection of engine, tyres, lights, and fluid levels.";
    }

    @Override
    public void perform() {
        log.info("Performing Basic Inspection: visual checks on engine, tyres, lights, fluids.");
    }
}
