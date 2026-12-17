package com.tripsync.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.tripsync.entity.Trip;
import com.tripsync.model.TripRequest;
import com.tripsync.model.TripResponse;
import com.tripsync.service.TripService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Trips")
@RestController
@RequestMapping("/api/trips")
public class TripController {

    @Autowired
    TripService tripService;

    @Operation(summary = "Preview dates and traveler count without saving")
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Success")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @PostMapping("/preview")
    TripResponse preview(@Valid @RequestBody TripRequest request) {
        return tripService.preview(request);
    }

    @Operation(summary = "Save a draft and return its tripId")
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Success")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @PostMapping("/postTrip")
    TripResponse postTrip(@Valid @RequestBody TripRequest request) {
        return tripService.postTripDetails(request);
    }

    @Operation(summary = "Count travelers on a saved trip")
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Success")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Trip not found", content = @Content)
    @GetMapping("/gettravelercount")
    public ResponseEntity<Integer> getTravelerCount(@RequestParam Long tripId) {
        return tripService.getTravelerCount(tripId);
    }

    @Operation(summary = "List traveler details for a saved trip")
    @ApiResponse(responseCode = "200", useReturnTypeSchema = true, description = "Success")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Trip not found", content = @Content)
    @GetMapping("/gettravelerdetailsbyid/{tripId}")
    public ResponseEntity<Trip> gettravelerdetailsbyid(@PathVariable Long tripId) {
        return tripService.gettravelerdetailsbyid(tripId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalidTrip(IllegalArgumentException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }
}
