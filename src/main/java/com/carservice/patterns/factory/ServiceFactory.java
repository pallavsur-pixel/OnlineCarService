package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;

/**
 * Factory Method Pattern - Abstract Creator.
 * Declares the factory method createService() that subclasses must implement.
 * Each concrete factory knows how to create its specific CarService product.
 */
public abstract class ServiceFactory {

    /**
     * Factory Method: creates and returns the concrete CarService product.
     * Subclasses override this to return the appropriate service type.
     */
    public abstract CarService createService();

    /**
     * Returns the ServiceType enum value this factory is responsible for.
     */
    public abstract ServiceType getServiceType();

    /**
     * Template method: creates the service and immediately executes it (for logging).
     * Demonstrates the factory method being called in context.
     */
    public CarService createAndLog() {
        CarService service = createService();
        service.execute();
        return service;
    }
}
