package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product B2 (Standard tier) */
@Slf4j
public class StandardCleaning implements CleaningProduct {

    @Override
    public String getName() { return "Standard Cleaning"; }

    @Override
    public String getDescription() {
        return "Full exterior wash, wax, interior vacuuming, and dashboard wipe-down.";
    }

    @Override
    public void perform() {
        log.info("Performing Standard Cleaning: exterior wash+wax, interior vacuum, dashboard clean.");
    }
}
