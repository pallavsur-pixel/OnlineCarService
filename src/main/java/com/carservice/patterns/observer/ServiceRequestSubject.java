package com.carservice.patterns.observer;

/**
 * Observer Pattern - Subject interface.
 *
 * Any component that manages service request state changes implements this
 * interface to maintain an observer list and broadcast events to them.
 */
public interface ServiceRequestSubject {

    /**
     * Registers an observer to be notified on future events.
     *
     * @param observer the observer to add
     */
    void registerObserver(ServiceRequestObserver observer);

    /**
     * Removes a previously registered observer.
     *
     * @param observer the observer to remove
     */
    void removeObserver(ServiceRequestObserver observer);

    /**
     * Notifies all currently registered observers with the given event.
     *
     * @param event the status change event to broadcast
     */
    void notifyObservers(ServiceRequestEvent event);
}
