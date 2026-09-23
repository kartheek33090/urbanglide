package com.klu.service;

import com.klu.entity.Driver;
import com.klu.repository.DriverRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByAvailableTrue();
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

    public void deleteDriver(Long id) {

        if (!driverRepository.existsById(id)) {
            throw new RuntimeException("Driver not found");
        }

        driverRepository.deleteById(id);
    }
}