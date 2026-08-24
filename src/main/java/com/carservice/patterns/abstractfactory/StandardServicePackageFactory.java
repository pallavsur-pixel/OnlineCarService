package com.carservice.patterns.abstractfactory;

import org.springframework.stereotype.Component;

/**
 * Abstract Factory Pattern - Concrete Factory for Standard tier.
 * Creates StandardInspection + StandardCleaning — always a matched pair.
 */
@Component
public class StandardServicePackageFactory extends ServicePackageFactory {

    @Override
    public InspectionProduct createInspection() {
        return new StandardInspection();
    }

    @Override
    public CleaningProduct createCleaning() {
        return new StandardCleaning();
    }
}
