package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product A3 (Premium tier) */
@Slf4j
public class PremiumInspection implements InspectionProduct {

    @Override
    public String getName() { return "Premium Inspection"; }

    @Override
    public String getDescription() {
        return "Full 100-point inspection: engine, transmission, AC, electricals, tyres, body, OBD deep scan, and test drive.";
    }

    @Override
    public void perform() {
        log.info("Performing Premium Inspection: 100-point check, deep OBD scan, test drive.");
    }
}
