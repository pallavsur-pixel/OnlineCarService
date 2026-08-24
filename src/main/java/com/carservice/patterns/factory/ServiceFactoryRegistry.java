package com.carservice.patterns.factory;

import com.carservice.enums.ServiceType;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * Factory Method Pattern - Registry.
 * Maps each ServiceType enum value to its corresponding concrete ServiceFactory.
 * Eliminates the need for switch/if-else chains in calling code.
 */
@Component
public class ServiceFactoryRegistry {

    private final Map<ServiceType, ServiceFactory> registry = new EnumMap<>(ServiceType.class);

    @PostConstruct
    public void init() {
        registry.put(ServiceType.OIL_CHANGE, new OilChangeFactory());
        registry.put(ServiceType.BRAKE_SERVICE, new BrakeServiceFactory());
        registry.put(ServiceType.ENGINE_REPAIR, new EngineRepairFactory());
        registry.put(ServiceType.AC_SERVICE, new ACServiceFactory());
    }

    /**
     * Returns the ServiceFactory for the given ServiceType.
     * @throws IllegalArgumentException if no factory is registered for the type
     */
    public ServiceFactory getFactory(ServiceType serviceType) {
        ServiceFactory factory = registry.get(serviceType);
        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for service type: " + serviceType);
        }
        return factory;
    }
}
