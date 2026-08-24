package com.carservice.patterns.observer;

/**
 * Observer Pattern - Observer interface.
 *
 * All concrete observers implement this interface.
 * The subject calls {@code update()} on each registered observer
 * whenever a service request status change occurs.
 */
public interface ServiceRequestObserver {

    /**
     * Called by the subject when a status change event fires.
     *
     * @param event contains the service request and old/new status values
     */
    void update(ServiceRequestEvent event);
}
