package com.tripsync.model;

import com.tripsync.entity.TripStatus;

public record TripResponse(String tripName, TripStatus status, long nights, int travelerCount,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        Long tripId) {}