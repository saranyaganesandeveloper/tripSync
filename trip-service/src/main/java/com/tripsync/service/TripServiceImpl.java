package com.tripsync.service;

import com.tripsync.entity.Trip;
import com.tripsync.entity.TripStatus;
import com.tripsync.exception.TripNotFoundException;
import com.tripsync.model.TripRequest;
import com.tripsync.model.TripResponse;
import com.tripsync.repository.TripRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class TripServiceImpl implements TripService {
    private final TripRepository repository;

    public TripServiceImpl(TripRepository repository) {
        this.repository = repository;
    }

    @Override
    public TripResponse preview(TripRequest request) {
        return response(newTrip(request));
    }

    @Override
    public TripResponse postTripDetails(TripRequest request) {
        return response(repository.save(newTrip(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<Integer> getTravelerCount(Long tripId) {
        Trip trip = repository.findById(tripId).orElseThrow(() -> new TripNotFoundException(tripId));
        return ResponseEntity.ok(trip.getTravelers().size());
    }

    @Override
    public ResponseEntity<Trip> gettravelerdetailsbyid(Long tripId) {
        Trip trip = repository.findById(tripId).orElseThrow(() -> new TripNotFoundException(tripId));
        return ResponseEntity.ok(trip);
    }

    private Trip newTrip(TripRequest request) {
        return new Trip(request.tripName(), request.origin(), request.destination(),
                request.startDate(), request.endDate(), request.budget(),
                request.travelers(), TripStatus.DRAFT);
    }

    private TripResponse response(Trip trip) {
        return new TripResponse(trip.getTripName(), trip.getStatus(), trip.nights(),
                trip.getTravelers().size(), trip.getId());
    }
}
