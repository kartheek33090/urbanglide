
package com.klu.controller;

import com.klu.dto.BookRideRequest;
import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.service.RideService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rides")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // Passenger books a ride
    @PostMapping
    public ResponseEntity<Ride> bookRide(
            @RequestBody BookRideRequest request,
            Authentication authentication) {

        Long passengerId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                rideService.bookRide(request, passengerId)
        );
    }

    // Admin views all rides
    @GetMapping
    public ResponseEntity<List<Ride>> getAllRides() {

        return ResponseEntity.ok(
                rideService.getAllRides()
        );
    }

    // View one ride with ownership verification
    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRide(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();
        String role = authentication.getAuthorities()
                .iterator().next().getAuthority();

        return ResponseEntity.ok(
                rideService.getRideForUser(id, userId, role)
        );
    }

    // Passenger views own rides
    @GetMapping("/my-rides")
    public ResponseEntity<List<Ride>> getMyRides(
            Authentication authentication) {

        Long passengerId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                rideService.getPassengerRides(passengerId)
        );
    }

    // Driver views only assigned rides
    @GetMapping("/my-assigned-rides")
    public ResponseEntity<List<Ride>> getMyAssignedRides(
            Authentication authentication) {

        Long driverUserId = (Long) authentication.getPrincipal();

        return ResponseEntity.ok(
                rideService.getDriverRides(driverUserId)
        );
    }

    // Admin or assigned driver updates ride status
    @PutMapping("/{id}/status")
    public ResponseEntity<Ride> updateStatus(
            @PathVariable Long id,
            @RequestParam RideStatus status,
            Authentication authentication) {

        Long userId = (Long) authentication.getPrincipal();
        String role = authentication.getAuthorities()
                .iterator().next().getAuthority();

        return ResponseEntity.ok(
                rideService.updateStatus(id, status, userId, role)
        );
    }

    // Admin assigns driver
    @PutMapping("/{id}/driver/{driverId}")
    public ResponseEntity<Ride> assignDriver(
            @PathVariable Long id,
            @PathVariable Long driverId) {

        return ResponseEntity.ok(
                rideService.assignDriver(id, driverId)
        );
    }
}
