
package com.klu.controller;

import com.klu.entity.Driver;
import com.klu.dto.DriverAvailabilityResponse;
import com.klu.dto.DriverInternalResponse;
import com.klu.service.DriverService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/drivers")
public class DriverController {

    private final DriverService driverService;

    @Value("${internal.service-key}")
    private String internalServiceKey;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @PostMapping
    public ResponseEntity<Driver> addDriver(@RequestBody Driver driver) {
        return ResponseEntity.ok(driverService.addDriver(driver));
    }

    @GetMapping
    public ResponseEntity<List<Driver>> getAllDrivers() {
        return ResponseEntity.ok(driverService.getAllDrivers());
    }

    @GetMapping("/me")
    public ResponseEntity<Driver> getMyProfile(Authentication authentication) {
        Long authUserId = (Long) authentication.getPrincipal();
        return ResponseEntity.ok(
                driverService.getDriverByAuthUserId(authUserId));
    }

    @GetMapping("/internal/by-auth-user/{authUserId}")
    public ResponseEntity<DriverInternalResponse> getDriverByAuthUserId(
            @PathVariable Long authUserId,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String providedKey) {

        System.out.println("BY-AUTH-USER ENDPOINT REACHED");

        validateInternalKey(providedKey);

        Driver driver = driverService.getDriverByAuthUserId(authUserId);

        DriverInternalResponse response = new DriverInternalResponse(
                driver.getId(),
                driver.getAuthUserId(),
                driver.isAvailable());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/internal/by-profile/{driverId}")
    public ResponseEntity<DriverInternalResponse> getDriverByProfileId(
            @PathVariable Long driverId,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String providedKey) {

        System.out.println("BY-PROFILE ENDPOINT REACHED");

        validateInternalKey(providedKey);

        Driver driver = driverService.getDriverById(driverId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Driver not found"));

        DriverInternalResponse response = new DriverInternalResponse(
                driver.getId(),
                driver.getAuthUserId(),
                driver.isAvailable());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Driver> getDriverById(@PathVariable Long id) {
        return driverService.getDriverById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/available")
    public ResponseEntity<List<DriverAvailabilityResponse>> getAvailableDrivers() {
        return ResponseEntity.ok(driverService.getAvailableDrivers());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Driver> updateDriver(
            @PathVariable Long id,
            @RequestBody Driver driver) {
        return ResponseEntity.ok(driverService.updateDriver(id, driver));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<Driver> updateAvailability(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String providedKey) {

        validateInternalKey(providedKey);

        Boolean available = request.get("available");

        if (available == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Available field is required");
        }

        return ResponseEntity.ok(
                driverService.updateAvailability(id, available));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDriver(@PathVariable Long id) {
        driverService.deleteDriver(id);
        return ResponseEntity.ok("Driver deleted successfully");
    }

    private void validateInternalKey(String providedKey) {

        System.out.println("INTERNAL KEY VALIDATION REACHED");

        if (providedKey == null || !MessageDigest.isEqual(
                internalServiceKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8))) {

            System.out.println("INTERNAL KEY DOES NOT MATCH");

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Invalid internal service key");
        }

        System.out.println("INTERNAL KEY MATCHED");
    }
}
