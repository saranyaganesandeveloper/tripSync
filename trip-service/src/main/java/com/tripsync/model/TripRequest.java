package com.tripsync.model;

import com.tripsync.entity.Traveler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@io.swagger.v3.oas.annotations.media.Schema(example = """
        {
          "tripName": "Las Vegas Family Vacation",
          "origin": "Chicago", "destination": "Las Vegas",
          "startDate": "2027-05-10", "endDate": "2027-05-15",
          "budget": 3000,
          "travelers": [
            {"firstName":"Sam","lastName":"Lee","dateOfBirth":"1990-01-01"},
            {"firstName":"Alex","lastName":"Lee","dateOfBirth":"1991-01-01"},
            {"firstName":"Jo","lastName":"Lee","dateOfBirth":"2018-01-01"}
          ]
        }
        """)
public record TripRequest(@NotBlank String tripName, @NotBlank String origin,
               @NotBlank String destination, @NotNull LocalDate startDate,
               @NotNull LocalDate endDate, @NotNull BigDecimal budget,
               @NotNull List<@NotNull @Valid Traveler> travelers) {}