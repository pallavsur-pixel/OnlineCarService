package com.carservice.patterns.abstractfactory;

import org.springframework.stereotype.Component;

/**
 * Abstract Factory Pattern - Concrete Factory for Basic tier.
 * Creates BasicInspection + BasicCleaning — always a matched pair.
 */
@Component
public class BasicServicePackageFactory extends ServicePackageFactory {

    @Override
    public InspectionProduct createInspection() {
        return new BasicInspection();
    }

    @Override
    public CleaningProduct createCleaning() {
        return new BasicCleaning();
    }
}
