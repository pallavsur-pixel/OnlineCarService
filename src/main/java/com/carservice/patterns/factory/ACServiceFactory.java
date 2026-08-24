package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;

/**
 * Factory Method Pattern - Concrete Creator.
 * Creates ACService instances.
 */
public class ACServiceFactory extends ServiceFactory {

    @Override
    public CarService createService() {
        return new ACService();
    }

    @Override
    public ServiceType getServiceType() {
        return ServiceType.AC_SERVICE;
    }
}
