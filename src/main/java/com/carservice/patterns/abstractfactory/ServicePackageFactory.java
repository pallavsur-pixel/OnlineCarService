package com.carservice.patterns.abstractfactory;

/**
 * Abstract Factory Pattern - Abstract Factory.
 * Declares the factory methods for creating the two product families:
 * InspectionProduct and CleaningProduct.
 * Concrete subclasses create tier-consistent product pairs.
 */
public abstract class ServicePackageFactory {

    /** Creates the inspection product for this tier */
    public abstract InspectionProduct createInspection();

    /** Creates the cleaning product for this tier */
    public abstract CleaningProduct createCleaning();

    /**
     * Convenience method: creates both products and returns them as a bundle.
     * Guarantees the inspection and cleaning objects always match the same tier.
     */
    public ServicePackageBundle getProductBundle() {
        return new ServicePackageBundle(createInspection(), createCleaning());
    }
}
