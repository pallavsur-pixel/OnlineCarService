package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;

/**
 * Factory Method Pattern - Concrete Creator.
 * Creates OilChangeService instances.
 */
public class OilChangeFactory extends ServiceFactory {

    @Override
    public CarService createService() {
        return new OilChangeService();
    }

    @Override
    public ServiceType getServiceType() {
        return ServiceType.OIL_CHANGE;
    }
}
