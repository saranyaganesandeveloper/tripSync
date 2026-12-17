package com.tripsync.exception;

public class TripNotFoundException extends RuntimeException {
    public TripNotFoundException(Long tripId) {
        super("Trip with id " + tripId + " was not found.");
    }
}
