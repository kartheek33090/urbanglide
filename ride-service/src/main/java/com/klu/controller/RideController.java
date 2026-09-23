package com.klu.controller;

import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.service.RideService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    public ResponseEntity<Ride> bookRide(
            @RequestBody Ride ride) {

        return ResponseEntity.ok(
                rideService.bookRide(ride)
        );
    }

    @GetMapping
    public ResponseEntity<List<Ride>> getAllRides() {

        return ResponseEntity.ok(
                rideService.getAllRides()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRide(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                rideService.getRide(id)
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Ride> updateStatus(
            @PathVariable Long id,
            @RequestParam RideStatus status) {

        return ResponseEntity.ok(
                rideService.updateStatus(id, status)
        );
    }

    @PutMapping("/{id}/driver/{driverId}")
    public ResponseEntity<Ride> assignDriver(
            @PathVariable Long id,
            @PathVariable Long driverId) {

        return ResponseEntity.ok(
                rideService.assignDriver(id, driverId)
        );
    }
}