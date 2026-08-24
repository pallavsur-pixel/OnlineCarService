package com.carservice.patterns.abstractfactory;

import lombok.extern.slf4j.Slf4j;

/** Abstract Factory Pattern - Concrete Product B3 (Premium tier) */
@Slf4j
public class PremiumCleaning implements CleaningProduct {

    @Override
    public String getName() { return "Premium Cleaning"; }

    @Override
    public String getDescription() {
        return "Full detail: exterior polish, ceramic coat, interior deep clean, leather conditioning, engine bay wash.";
    }

    @Override
    public void perform() {
        log.info("Performing Premium Cleaning: full detail, ceramic coat, deep interior clean.");
    }
}
