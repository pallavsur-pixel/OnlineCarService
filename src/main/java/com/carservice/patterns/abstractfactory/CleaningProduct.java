package com.carservice.patterns.abstractfactory;

/**
 * Abstract Factory Pattern - Abstract Product B.
 * Defines the contract for all cleaning products across package tiers.
 */
public interface CleaningProduct {

    /** Returns the name of this cleaning product (e.g. "Basic Cleaning") */
    String getName();

    /** Returns a description of what this cleaning covers */
    String getDescription();

    /** Simulates performing the cleaning (used for logging/demo) */
    void perform();
}
