package com.klu.service;

import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.repository.RideRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RideService {

    private final RideRepository rideRepository;

    public RideService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    public Ride bookRide(Ride ride) {

        ride.setStatus(RideStatus.REQUESTED);

        return rideRepository.save(ride);
    }

    public List<Ride> getAllRides() {
        return rideRepository.findAll();
    }

    public Ride getRide(Long id) {

        return rideRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Ride not found"));
    }

    public Ride updateStatus(Long id, RideStatus status) {

        Ride ride = getRide(id);

        ride.setStatus(status);

        return rideRepository.save(ride);
    }

    public Ride assignDriver(Long id, Long driverId) {

        Ride ride = getRide(id);

        ride.setDriverId(driverId);
        ride.setStatus(RideStatus.ACCEPTED);

        return rideRepository.save(ride);
    }
}