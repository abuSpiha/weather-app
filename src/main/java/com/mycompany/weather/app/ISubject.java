package com.mycompany.weather.app;

/**
 * ============================================================================
 * BEHAVIORAL PATTERN: OBSERVER - SUBJECT INTERFACE
 * ============================================================================
 * 
 * Purpose: Defines the contract for the Subject (data source) that
 * maintains a list of observers and notifies them of state changes.
 * 
 * The Subject is responsible for:
 * - Maintaining a list of observers
 * - Providing methods to register/remove observers
 * - Notifying all observers when state changes
 * ============================================================================
 */
public interface ISubject {

    /**
     * Register a new observer to receive updates
     * 
     * @param observer The observer to register
     */
    void registerObserver(IObserver observer);

    /**
     * Remove an observer from the notification list
     * 
     * @param observer The observer to remove
     */
    void removeObserver(IObserver observer);

    /**
     * Notify all registered observers of a state change
     */
    void notifyObservers();
}
