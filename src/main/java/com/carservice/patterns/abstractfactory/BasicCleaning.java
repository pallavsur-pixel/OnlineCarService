package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product B1 (Basic tier) */
@Slf4j
public class BasicCleaning implements CleaningProduct {

    @Override
    public String getName() { return "Basic Cleaning"; }

    @Override
    public String getDescription() {
        return "Exterior wash and interior vacuuming.";
    }

    @Override
    public void perform() {
        log.info("Performing Basic Cleaning: exterior wash and interior vacuum.");
    }
}
