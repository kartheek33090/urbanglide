
package com.klu.controller;

import com.klu.entity.Driver;
import com.klu.service.DriverService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DriverControllerTest {

    private DriverService driverService;
    private DriverController driverController;
    private MockMvc mockMvc;

    private static final String INTERNAL_KEY =
            "urbanglide-internal-2026";

    @BeforeEach
    void setup() {

        driverService = mock(DriverService.class);

        driverController = new DriverController(driverService);

        ReflectionTestUtils.setField(
                driverController,
                "internalServiceKey",
                INTERNAL_KEY
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(driverController)
                .build();
    }

    @Test
    void testAddDriver() throws Exception {

        Driver driver = new Driver();

        when(driverService.addDriver(any(Driver.class)))
                .thenReturn(driver);

        mockMvc.perform(post("/drivers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Test Driver",
                        "phone": "9999999999",
                        "vehicleNumber": "AP01AB1234",
                        "vehicleType": "CAR",
                        "available": true,
                        "latitude": 16.5,
                        "longitude": 80.6
                    }
                    """))
                .andExpect(status().isOk());

        verify(driverService).addDriver(any(Driver.class));
    }

    @Test
    void testGetAllDrivers() throws Exception {

        when(driverService.getAllDrivers())
                .thenReturn(List.of());

        mockMvc.perform(get("/drivers"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(driverService).getAllDrivers();
    }

    @Test
    void testGetDriverByIdNotFound() throws Exception {

        when(driverService.getDriverById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/drivers/999"))
                .andExpect(status().isNotFound());

        verify(driverService).getDriverById(999L);
    }

    @Test
    void testGetAvailableDrivers() throws Exception {

        when(driverService.getAvailableDrivers())
                .thenReturn(List.of());

        mockMvc.perform(get("/drivers/available"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(driverService).getAvailableDrivers();
    }

    @Test
    void testUpdateDriver() throws Exception {

        Driver driver = new Driver();

        when(driverService.updateDriver(eq(1L), any(Driver.class)))
                .thenReturn(driver);

        mockMvc.perform(put("/drivers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Updated Driver",
                        "phone": "8888888888",
                        "vehicleNumber": "AP02CD5678",
                        "vehicleType": "CAR",
                        "available": true,
                        "latitude": 16.6,
                        "longitude": 80.7
                    }
                    """))
                .andExpect(status().isOk());

        verify(driverService).updateDriver(eq(1L), any(Driver.class));
    }

    @Test
    void testUpdateAvailability() throws Exception {

        Driver driver = new Driver();

        when(driverService.updateAvailability(1L, true))
                .thenReturn(driver);

        mockMvc.perform(put("/drivers/1/availability")
                .header("X-INTERNAL-SERVICE-KEY", INTERNAL_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "available": true
                    }
                    """))
                .andExpect(status().isOk());

        verify(driverService).updateAvailability(1L, true);
    }

    @Test
    void testUpdateAvailabilityMissingField() throws Exception {

        mockMvc.perform(put("/drivers/1/availability")
                .header("X-INTERNAL-SERVICE-KEY", INTERNAL_KEY)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());

        verify(driverService, never())
                .updateAvailability(anyLong(), anyBoolean());
    }

    @Test
    void testDeleteDriver() throws Exception {

        doNothing().when(driverService).deleteDriver(1L);

        mockMvc.perform(delete("/drivers/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Driver deleted successfully"));

        verify(driverService).deleteDriver(1L);
    }

    @Test
    void testInternalEndpointRejectsInvalidKey() throws Exception {

        mockMvc.perform(get("/drivers/internal/by-auth-user/24")
                .header("X-INTERNAL-SERVICE-KEY", "wrong-key"))
                .andExpect(status().isForbidden());

        verify(driverService, never())
                .getDriverByAuthUserId(anyLong());
    }
}
