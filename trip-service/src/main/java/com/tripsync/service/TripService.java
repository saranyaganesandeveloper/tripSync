package com.tripsync.service;

import com.tripsync.model.TripRequest;
import com.tripsync.model.TripResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import com.tripsync.entity.Trip;

public interface TripService {

    TripResponse preview(TripRequest request);
    TripResponse postTripDetails(@Valid TripRequest request);

    ResponseEntity<Integer> getTravelerCount(Long tripId);

    ResponseEntity<Trip> gettravelerdetailsbyid(Long tripId);
}
