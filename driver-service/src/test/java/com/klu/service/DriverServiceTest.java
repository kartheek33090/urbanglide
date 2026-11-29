
package com.klu.service;

import com.klu.entity.Driver;
import com.klu.repository.DriverRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private DriverService driverService;

    private Driver createDriver() {
        Driver driver = new Driver();
        driver.setName("Test Driver");
        driver.setPhone("9999999999");
        driver.setVehicleNumber("AP01AB1234");
        driver.setVehicleType("CAR");
        driver.setAvailable(true);
        driver.setLatitude(16.5);
        driver.setLongitude(80.6);
        return driver;
    }

    @Test
    void testAddDriver() {
        Driver driver = createDriver();

        when(driverRepository.save(driver)).thenReturn(driver);

        Driver result = driverService.addDriver(driver);

        assertNotNull(result);
        assertEquals("Test Driver", result.getName());
        verify(driverRepository).save(driver);
    }

    @Test
    void testGetAllDrivers() {
        when(driverRepository.findAll())
                .thenReturn(List.of(createDriver()));

        List<Driver> result = driverService.getAllDrivers();

        assertEquals(1, result.size());
        verify(driverRepository).findAll();
    }

    @Test
    void testGetDriverById() {
        Driver driver = createDriver();

        when(driverRepository.findById(1L))
                .thenReturn(Optional.of(driver));

        Optional<Driver> result = driverService.getDriverById(1L);

        assertTrue(result.isPresent());
        assertEquals("Test Driver", result.get().getName());
    }

    @Test
    void testGetDriverByAuthUserId() {
        Driver driver = createDriver();

        when(driverRepository.findByAuthUserId(24L))
                .thenReturn(Optional.of(driver));

        Driver result = driverService.getDriverByAuthUserId(24L);

        assertNotNull(result);
        assertEquals("Test Driver", result.getName());
    }

    @Test
    void testGetAvailableDrivers() {
        Driver driver = createDriver();

        when(driverRepository.findByAvailableTrue())
                .thenReturn(List.of(driver));

        var result = driverService.getAvailableDrivers();

        assertEquals(1, result.size());
        verify(driverRepository).findByAvailableTrue();
    }

    @Test
    void testUpdateDriver() {
        Driver existing = createDriver();

        Driver updated = createDriver();
        updated.setName("Updated Driver");
        updated.setPhone("8888888888");

        when(driverRepository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(driverRepository.save(existing))
                .thenReturn(existing);

        Driver result = driverService.updateDriver(1L, updated);

        assertEquals("Updated Driver", result.getName());
        assertEquals("8888888888", result.getPhone());
        verify(driverRepository).save(existing);
    }

    @Test
    void testUpdateAvailability() {
        Driver driver = createDriver();

        when(driverRepository.findById(1L))
                .thenReturn(Optional.of(driver));

        when(driverRepository.save(driver))
                .thenReturn(driver);

        Driver result = driverService.updateAvailability(1L, false);

        assertFalse(result.isAvailable());
        verify(driverRepository).save(driver);
    }

    @Test
    void testDeleteDriver() {
        when(driverRepository.existsById(1L))
                .thenReturn(true);

        assertDoesNotThrow(() ->
                driverService.deleteDriver(1L));

        verify(driverRepository).deleteById(1L);
    }
}
