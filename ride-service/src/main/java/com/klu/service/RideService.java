
package com.klu.service;

import com.klu.client.DriverClient;
import com.klu.client.PaymentClient;
import com.klu.dto.BookRideRequest;
import com.klu.dto.DriverInternalResponse;
import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.repository.RideRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final FareService fareService;
    private final DriverClient driverClient;
    private final PaymentClient paymentClient;

    @Value("${internal.service-key}")
    private String internalServiceKey;

    public RideService(
            RideRepository rideRepository,
            FareService fareService,
            DriverClient driverClient,
            PaymentClient paymentClient) {

        this.rideRepository = rideRepository;
        this.fareService = fareService;
        this.driverClient = driverClient;
        this.paymentClient = paymentClient;
    }

    // Passenger books a ride
    public Ride bookRide(BookRideRequest request, Long passengerId) {

        Ride ride = new Ride();

        ride.setPassengerId(passengerId);
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());

        double fare = fareService.calculateFare(
                request.getDistanceInKm()
        );

        ride.setFare(fare);
        ride.setStatus(RideStatus.REQUESTED);

        return rideRepository.save(ride);
    }

    // Admin views all rides
    public List<Ride> getAllRides() {
        return rideRepository.findAll();
    }

    // Find ride by ID
    public Ride getRide(Long id) {
        return rideRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));
    }

    // Find driver using Auth User ID
    private DriverInternalResponse getDriverProfile(Long authUserId) {

        return driverClient.getDriverByAuthUserId(
                authUserId,
                internalServiceKey
        );
    }

    // Passenger, driver or admin views a ride
    public Ride getRideForUser(Long id, Long userId, String role) {

        Ride ride = getRide(id);

        if ("ROLE_ADMIN".equals(role)) {
            return ride;
        }

        if ("ROLE_PASSENGER".equals(role)
                && ride.getPassengerId().equals(userId)) {
            return ride;
        }

        if ("ROLE_DRIVER".equals(role)) {

            DriverInternalResponse driver = getDriverProfile(userId);

            if (ride.getDriverId() != null
                    && ride.getDriverId().equals(driver.getId())) {
                return ride;
            }
        }

        throw new RuntimeException(
                "You are not allowed to view this ride"
        );
    }

    // Passenger views their own rides
    public List<Ride> getPassengerRides(Long passengerId) {
        return rideRepository.findByPassengerId(passengerId);
    }

    // Driver views only their assigned rides
    public List<Ride> getDriverRides(Long authUserId) {

        DriverInternalResponse driver = getDriverProfile(authUserId);

        return rideRepository.findByDriverId(driver.getId());
    }

    // Driver and admin update ride status
    public Ride updateStatus(
            Long id,
            RideStatus status,
            Long userId,
            String role) {

        Ride ride = getRide(id);

        DriverInternalResponse driver = null;

        if ("ROLE_DRIVER".equals(role)) {

            driver = getDriverProfile(userId);

            if (ride.getDriverId() == null
                    || !ride.getDriverId().equals(driver.getId())) {

                throw new RuntimeException(
                        "You are not assigned to this ride"
                );
            }

            if (status == RideStatus.DRIVER_ARRIVED) {

                if (ride.getStatus() != RideStatus.ACCEPTED) {
                    throw new RuntimeException(
                            "Ride must be accepted first"
                    );
                }

            } else if (status == RideStatus.IN_PROGRESS) {

                if (ride.getStatus() != RideStatus.DRIVER_ARRIVED) {
                    throw new RuntimeException(
                            "Driver must reach pickup first"
                    );
                }

            } else if (status == RideStatus.COMPLETED) {

                if (ride.getStatus() != RideStatus.IN_PROGRESS) {
                    throw new RuntimeException(
                            "Ride must be in progress first"
                    );
                }

            } else {
                throw new RuntimeException(
                        "Invalid driver status update"
                );
            }

        } else if (!"ROLE_ADMIN".equals(role)) {

            throw new RuntimeException("Not authorized");
        }

        // Automatically register payment when ride is completed
        if (status == RideStatus.COMPLETED) {

            if (ride.getDriverId() == null) {
                throw new RuntimeException(
                        "Cannot register payment without an assigned driver"
                );
            }

            paymentClient.registerCompletedRidePayment(
                    internalServiceKey,
                    ride.getId(),
                    ride.getPassengerId(),
                    ride.getDriverId(),
                    ride.getFare()
            );

            // Make driver available again
            driverClient.updateDriverAvailability(
                    ride.getDriverId(),
                    Map.of("available", true),
                    internalServiceKey
            );
        }

        ride.setStatus(status);

        return rideRepository.save(ride);
    }

    // Admin assigns an available driver
    public Ride assignDriver(Long id, Long driverId) {

        Ride ride = getRide(id);

        if (ride.getStatus() != RideStatus.REQUESTED) {
            throw new RuntimeException(
                    "Only requested rides can be assigned"
            );
        }

        if (ride.getDriverId() != null) {
            throw new RuntimeException(
                    "Ride already has a driver"
            );
        }

        DriverInternalResponse driver =
                driverClient.getDriverByProfileId(
                        driverId,
                        internalServiceKey
                );

        if (!driver.isAvailable()) {
            throw new RuntimeException(
                    "Selected driver is not available"
            );
        }

        driverClient.updateDriverAvailability(
                driverId,
                Map.of("available", false),
                internalServiceKey
        );

        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);

        return rideRepository.save(ride);
    }
}
