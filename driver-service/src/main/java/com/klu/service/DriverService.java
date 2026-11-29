
package com.klu.service;

import com.klu.entity.Driver;
import com.klu.dto.DriverAvailabilityResponse;
import com.klu.repository.DriverRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DriverService {

    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public Driver addDriver(Driver driver) {
        return driverRepository.save(driver);
    }

    public List<Driver> getAllDrivers() {
        return driverRepository.findAll();
    }

    public Optional<Driver> getDriverById(Long id) {
        return driverRepository.findById(id);
    }

    public Driver getDriverByAuthUserId(Long authUserId) {
        return driverRepository.findByAuthUserId(authUserId)
                .orElseThrow(() ->
                        new RuntimeException("Driver profile not found"));
    }

    public List<DriverAvailabilityResponse> getAvailableDrivers() {

        return driverRepository.findByAvailableTrue()
                .stream()
                .map(driver -> new DriverAvailabilityResponse(
                        driver.getId(),
                        driver.getName(),
                        driver.getVehicleType(),
                        driver.getLatitude(),
                        driver.getLongitude()
                ))
                .collect(Collectors.toList());
    }

    public Driver updateDriver(Long id, Driver updatedDriver) {

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found"));

        driver.setName(updatedDriver.getName());
        driver.setPhone(updatedDriver.getPhone());
        driver.setVehicleNumber(updatedDriver.getVehicleNumber());
        driver.setVehicleType(updatedDriver.getVehicleType());
        driver.setAvailable(updatedDriver.isAvailable());
        driver.setLatitude(updatedDriver.getLatitude());
        driver.setLongitude(updatedDriver.getLongitude());

        return driverRepository.save(driver);
    }

    // Change driver availability
    public Driver updateAvailability(Long id, boolean available) {

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found"));

        driver.setAvailable(available);

        return driverRepository.save(driver);
    }

    public void deleteDriver(Long id) {

        if (!driverRepository.existsById(id)) {
            throw new RuntimeException("Driver not found");
        }

        driverRepository.deleteById(id);
    }
}
