package com.carservice.patterns.abstractfactory;

/**
 * Abstract Factory Pattern - Abstract Product A.
 * Defines the contract for all inspection products across package tiers.
 */
public interface InspectionProduct {

    /** Returns the name of this inspection product (e.g. "Basic Inspection") */
    String getName();

    /** Returns a description of what this inspection covers */
    String getDescription();

    /** Simulates performing the inspection (used for logging/demo) */
    void perform();
}
