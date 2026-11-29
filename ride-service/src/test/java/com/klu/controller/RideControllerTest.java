
package com.klu.controller;

import com.klu.dto.BookRideRequest;
import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.service.RideService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RideControllerTest {

    private RideService rideService;
    private RideController rideController;
    private MockMvc mockMvc;

    @BeforeEach
    void setup() {

        rideService = mock(RideService.class);

        rideController = new RideController(rideService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(rideController)
                .build();
    }

    private Authentication createAuthentication(
            Long userId,
            String role) {

        return new UsernamePasswordAuthenticationToken(
                userId,
                null,
                List.of(new SimpleGrantedAuthority(role))
        );
    }

    private Ride createRide() {

        Ride ride = new Ride();

        ride.setPassengerId(23L);
        ride.setDriverId(40L);
        ride.setPickupLocation("Vijayawada");
        ride.setDropLocation("Guntur");
        ride.setFare(194.0);
        ride.setStatus(RideStatus.REQUESTED);

        return ride;
    }

    @Test
    void testBookRide() throws Exception {

        Ride ride = createRide();

        when(rideService.bookRide(
                any(BookRideRequest.class),
                eq(23L)
        )).thenReturn(ride);

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setUserPrincipal(
                createAuthentication(23L, "ROLE_PASSENGER")
        );

        mockMvc.perform(post("/rides")
                .principal(createAuthentication(23L, "ROLE_PASSENGER"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "pickupLocation": "Vijayawada",
                        "dropLocation": "Guntur",
                        "distanceInKm": 12.0
                    }
                    """))
                .andExpect(status().isOk());

        verify(rideService).bookRide(
                any(BookRideRequest.class),
                eq(23L)
        );
    }

    @Test
    void testGetAllRides() throws Exception {

        when(rideService.getAllRides())
                .thenReturn(List.of(createRide()));

        mockMvc.perform(get("/rides"))
                .andExpect(status().isOk());

        verify(rideService).getAllRides();
    }

    @Test
    void testGetRide() throws Exception {

        Ride ride = createRide();

        when(rideService.getRideForUser(
                1L,
                23L,
                "ROLE_PASSENGER"
        )).thenReturn(ride);

        mockMvc.perform(get("/rides/1")
                .principal(createAuthentication(
                        23L,
                        "ROLE_PASSENGER"
                )))
                .andExpect(status().isOk());

        verify(rideService).getRideForUser(
                1L,
                23L,
                "ROLE_PASSENGER"
        );
    }

    @Test
    void testGetMyRides() throws Exception {

        when(rideService.getPassengerRides(23L))
                .thenReturn(List.of(createRide()));

        mockMvc.perform(get("/rides/my-rides")
                .principal(createAuthentication(
                        23L,
                        "ROLE_PASSENGER"
                )))
                .andExpect(status().isOk());

        verify(rideService).getPassengerRides(23L);
    }

    @Test
    void testGetMyAssignedRides() throws Exception {

        when(rideService.getDriverRides(24L))
                .thenReturn(List.of(createRide()));

        mockMvc.perform(get("/rides/my-assigned-rides")
                .principal(createAuthentication(
                        24L,
                        "ROLE_DRIVER"
                )))
                .andExpect(status().isOk());

        verify(rideService).getDriverRides(24L);
    }

    @Test
    void testUpdateStatus() throws Exception {

        Ride ride = createRide();

        when(rideService.updateStatus(
                1L,
                RideStatus.DRIVER_ARRIVED,
                24L,
                "ROLE_DRIVER"
        )).thenReturn(ride);

        mockMvc.perform(put("/rides/1/status")
                .param("status", "DRIVER_ARRIVED")
                .principal(createAuthentication(
                        24L,
                        "ROLE_DRIVER"
                )))
                .andExpect(status().isOk());

        verify(rideService).updateStatus(
                1L,
                RideStatus.DRIVER_ARRIVED,
                24L,
                "ROLE_DRIVER"
        );
    }

    @Test
    void testAssignDriver() throws Exception {

        Ride ride = createRide();

        when(rideService.assignDriver(1L, 40L))
                .thenReturn(ride);

        mockMvc.perform(put("/rides/1/driver/40"))
                .andExpect(status().isOk());

        verify(rideService).assignDriver(1L, 40L);
    }
}
