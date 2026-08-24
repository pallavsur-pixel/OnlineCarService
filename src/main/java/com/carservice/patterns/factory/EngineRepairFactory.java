package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;

/**
 * Factory Method Pattern - Concrete Creator.
 * Creates EngineRepairService instances.
 */
public class EngineRepairFactory extends ServiceFactory {

    @Override
    public CarService createService() {
        return new EngineRepairService();
    }

    @Override
    public ServiceType getServiceType() {
        return ServiceType.ENGINE_REPAIR;
    }
}
