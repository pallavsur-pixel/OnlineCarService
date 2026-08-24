package com.carservice.patterns.abstractfactory;

import org.springframework.stereotype.Component;

/**
 * Abstract Factory Pattern - Concrete Factory for Premium tier.
 * Creates PremiumInspection + PremiumCleaning — always a matched pair.
 */
@Component
public class PremiumServicePackageFactory extends ServicePackageFactory {

    @Override
    public InspectionProduct createInspection() {
        return new PremiumInspection();
    }

    @Override
    public CleaningProduct createCleaning() {
        return new PremiumCleaning();
    }
}
