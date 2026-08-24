package com.carservice.patterns.abstractfactory;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Abstract Factory Pattern - Product Bundle.
 * Holds the pair of related products (InspectionProduct + CleaningProduct)
 * created by a concrete ServicePackageFactory.
 */
@Getter
@AllArgsConstructor
public class ServicePackageBundle {

    private final InspectionProduct inspectionProduct;
    private final CleaningProduct cleaningProduct;

    public String getInspectionName() {
        return inspectionProduct.getName();
    }

    public String getCleaningName() {
        return cleaningProduct.getName();
    }
}
