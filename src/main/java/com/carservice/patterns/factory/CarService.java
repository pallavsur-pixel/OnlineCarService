package com.carservice.patterns.factory;

/**
 * Factory Method Pattern - Product interface.
 * Represents a car service that can be created by a ServiceFactory.
 */
public interface CarService {

    /** Human-readable name of the service (e.g. "Oil Change") */
    String getServiceName();

    /** Short description of what this service involves */
    String getDescription();

    /** Base estimated cost in INR */
    double getBaseCost();

    /** Executes / describes the service (used for logging/demo) */
    void execute();
}
