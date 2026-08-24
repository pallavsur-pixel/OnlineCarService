package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;

/**
 * Factory Method Pattern - Concrete Creator.
 * Creates BrakeService instances.
 */
public class BrakeServiceFactory extends ServiceFactory {

    @Override
    public CarService createService() {
        return new BrakeService();
    }

    @Override
    public ServiceType getServiceType() {
        return ServiceType.BRAKE_SERVICE;
    }
}
