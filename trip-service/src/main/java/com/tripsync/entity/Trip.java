package com.tripsync.entity;

import jakarta.persistence.*;
import java.util.ArrayList;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static java.time.temporal.ChronoUnit.DAYS;

@Entity
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String tripName;
    private String origin;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal budget;

    @ElementCollection
    @OrderColumn(name = "traveler_index")
    private List<Traveler> travelers = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private TripStatus status;

    protected Trip() {
        // JPA populates the fields after construction.
    }

    public Trip(String tripName, String origin, String destination,
                   LocalDate startDate, LocalDate endDate, BigDecimal budget,
                   List<Traveler> travelers, TripStatus status) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }
        if (budget == null || budget.signum() <= 0) {
            throw new IllegalArgumentException("Budget must be positive.");
        }
        if (travelers == null || travelers.isEmpty()) {
            throw new IllegalArgumentException("Add at least one traveler.");
        }
        this.tripName = tripName;
        this.origin = origin;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.budget = budget;
        this.travelers.addAll(travelers);
        this.status = status;
    }

    public Long getId() { return id; }
    public String getTripName() { return tripName; }
    public TripStatus getStatus() { return status; }
    public List<Traveler> getTravelers() {
        return List.copyOf(travelers);
    }

    public long nights() {
        return DAYS.between(startDate, endDate);
    }
}
