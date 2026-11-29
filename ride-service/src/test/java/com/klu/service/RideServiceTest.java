
package com.klu.service;

import com.klu.client.DriverClient;
import com.klu.client.PaymentClient;
import com.klu.dto.BookRideRequest;
import com.klu.dto.DriverInternalResponse;
import com.klu.entity.Ride;
import com.klu.entity.RideStatus;
import com.klu.repository.RideRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private FareService fareService;

    @Mock
    private DriverClient driverClient;

    @Mock
    private PaymentClient paymentClient;

    @InjectMocks
    private RideService rideService;

    private static final String INTERNAL_KEY =
            "urbanglide-internal-2026";

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(
                rideService,
                "internalServiceKey",
                INTERNAL_KEY
        );
    }

    private Ride createRide() {

        Ride ride = new Ride();

        ReflectionTestUtils.setField(ride, "id", 1L);

        ride.setPassengerId(23L);
        ride.setDriverId(40L);
        ride.setPickupLocation("Vijayawada");
        ride.setDropLocation("Guntur");
        ride.setFare(194.0);
        ride.setStatus(RideStatus.REQUESTED);

        return ride;
    
    }

    private DriverInternalResponse createDriver() {

        return new DriverInternalResponse(
                40L,
                24L,
                true
        );
    }

    @Test
    void testBookRide() {

        BookRideRequest request = new BookRideRequest();

        request.setPickupLocation("Vijayawada");
        request.setDropLocation("Guntur");
        request.setDistanceInKm(12.0);

        Ride ride = createRide();

        when(fareService.calculateFare(12.0))
                .thenReturn(194.0);

        when(rideRepository.save(any(Ride.class)))
                .thenReturn(ride);

        Ride result = rideService.bookRide(request, 23L);

        assertNotNull(result);
        assertEquals(23L, result.getPassengerId());
        assertEquals("Vijayawada", result.getPickupLocation());
        assertEquals("Guntur", result.getDropLocation());
        assertEquals(194.0, result.getFare());
        assertEquals(RideStatus.REQUESTED, result.getStatus());

        verify(fareService).calculateFare(12.0);
        verify(rideRepository).save(any(Ride.class));
    }

    @Test
    void testGetAllRides() {

        when(rideRepository.findAll())
                .thenReturn(List.of(createRide()));

        List<Ride> result = rideService.getAllRides();

        assertEquals(1, result.size());

        verify(rideRepository).findAll();
    }

    @Test
    void testGetRide() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        Ride result = rideService.getRide(1L);

        assertNotNull(result);
        assertEquals(23L, result.getPassengerId());
    }

    @Test
    void testGetRideNotFound() {

        when(rideRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> rideService.getRide(999L)
        );
    }

    @Test
    void testGetRideForAdmin() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        Ride result = rideService.getRideForUser(
                1L,
                1L,
                "ROLE_ADMIN"
        );

        assertNotNull(result);
    }

    @Test
    void testGetRideForPassenger() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        Ride result = rideService.getRideForUser(
                1L,
                23L,
                "ROLE_PASSENGER"
        );

        assertNotNull(result);
        assertEquals(23L, result.getPassengerId());
    }

    @Test
    void testPassengerCannotViewOtherRide() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        assertThrows(
                RuntimeException.class,
                () -> rideService.getRideForUser(
                        1L,
                        99L,
                        "ROLE_PASSENGER"
                )
        );
    }

    @Test
    void testGetRideForAssignedDriver() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        Ride result = rideService.getRideForUser(
                1L,
                24L,
                "ROLE_DRIVER"
        );

        assertNotNull(result);
        assertEquals(40L, result.getDriverId());
    }

    @Test
    void testGetPassengerRides() {

        when(rideRepository.findByPassengerId(23L))
                .thenReturn(List.of(createRide()));

        List<Ride> result = rideService.getPassengerRides(23L);

        assertEquals(1, result.size());

        verify(rideRepository).findByPassengerId(23L);
    }

    @Test
    void testGetDriverRides() {

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        when(rideRepository.findByDriverId(40L))
                .thenReturn(List.of(createRide()));

        List<Ride> result = rideService.getDriverRides(24L);

        assertEquals(1, result.size());

        verify(rideRepository).findByDriverId(40L);
    }

    @Test
    void testAssignDriver() {

        Ride ride = createRide();
        ride.setDriverId(null);
        ride.setStatus(RideStatus.REQUESTED);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByProfileId(
                40L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        when(rideRepository.save(ride))
                .thenReturn(ride);

        Ride result = rideService.assignDriver(1L, 40L);

        assertEquals(40L, result.getDriverId());
        assertEquals(RideStatus.ACCEPTED, result.getStatus());

        verify(driverClient).updateDriverAvailability(
                eq(40L),
                eq(Map.of("available", false)),
                eq(INTERNAL_KEY)
        );

        verify(rideRepository).save(ride);
    }

    @Test
    void testAssignUnavailableDriver() {

        Ride ride = createRide();
        ride.setDriverId(null);
        ride.setStatus(RideStatus.REQUESTED);

        DriverInternalResponse unavailableDriver =
                new DriverInternalResponse(40L, 24L, false);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByProfileId(
                40L,
                INTERNAL_KEY
        )).thenReturn(unavailableDriver);

        assertThrows(
                RuntimeException.class,
                () -> rideService.assignDriver(1L, 40L)
        );

        verify(rideRepository, never()).save(any(Ride.class));
    }

    @Test
    void testAssignDriverToNonRequestedRide() {

        Ride ride = createRide();
        ride.setStatus(RideStatus.ACCEPTED);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        assertThrows(
                RuntimeException.class,
                () -> rideService.assignDriver(1L, 40L)
        );
    }

    @Test
    void testAssignDriverWhenAlreadyAssigned() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        assertThrows(
                RuntimeException.class,
                () -> rideService.assignDriver(1L, 41L)
        );
    }

    @Test
    void testDriverArrived() {

        Ride ride = createRide();
        ride.setStatus(RideStatus.ACCEPTED);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        when(rideRepository.save(ride))
                .thenReturn(ride);

        Ride result = rideService.updateStatus(
                1L,
                RideStatus.DRIVER_ARRIVED,
                24L,
                "ROLE_DRIVER"
        );

        assertEquals(RideStatus.DRIVER_ARRIVED, result.getStatus());
    }

    @Test
    void testRideInProgress() {

        Ride ride = createRide();
        ride.setStatus(RideStatus.DRIVER_ARRIVED);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        when(rideRepository.save(ride))
                .thenReturn(ride);

        Ride result = rideService.updateStatus(
                1L,
                RideStatus.IN_PROGRESS,
                24L,
                "ROLE_DRIVER"
        );

        assertEquals(RideStatus.IN_PROGRESS, result.getStatus());
    }

    @Test
    void testCompleteRideAndRegisterPayment() {

        Ride ride = createRide();
        ride.setStatus(RideStatus.IN_PROGRESS);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        when(rideRepository.save(ride))
                .thenReturn(ride);

        Ride result = rideService.updateStatus(
                1L,
                RideStatus.COMPLETED,
                24L,
                "ROLE_DRIVER"
        );

        assertEquals(RideStatus.COMPLETED, result.getStatus());

        verify(paymentClient).registerCompletedRidePayment(
                INTERNAL_KEY,
                1L,
                23L,
                40L,
                194.0
        );

        verify(driverClient).updateDriverAvailability(
                eq(40L),
                eq(Map.of("available", true)),
                eq(INTERNAL_KEY)
        );
    }

    @Test
    void testDriverCannotUpdateUnassignedRide() {

        Ride ride = createRide();
        ride.setDriverId(null);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        assertThrows(
                RuntimeException.class,
                () -> rideService.updateStatus(
                        1L,
                        RideStatus.DRIVER_ARRIVED,
                        24L,
                        "ROLE_DRIVER"
                )
        );
    }

    @Test
    void testDriverCannotSkipRideStatus() {

        Ride ride = createRide();
        ride.setStatus(RideStatus.ACCEPTED);

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(driverClient.getDriverByAuthUserId(
                24L,
                INTERNAL_KEY
        )).thenReturn(createDriver());

        assertThrows(
                RuntimeException.class,
                () -> rideService.updateStatus(
                        1L,
                        RideStatus.COMPLETED,
                        24L,
                        "ROLE_DRIVER"
                )
        );
    }

    @Test
    void testPassengerCannotUpdateRideStatus() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        assertThrows(
                RuntimeException.class,
                () -> rideService.updateStatus(
                        1L,
                        RideStatus.COMPLETED,
                        23L,
                        "ROLE_PASSENGER"
                )
        );
    }

    @Test
    void testAdminCanUpdateRideStatus() {

        Ride ride = createRide();

        when(rideRepository.findById(1L))
                .thenReturn(Optional.of(ride));

        when(rideRepository.save(ride))
                .thenReturn(ride);

        Ride result = rideService.updateStatus(
                1L,
                RideStatus.CANCELLED,
                1L,
                "ROLE_ADMIN"
        );

        assertEquals(RideStatus.CANCELLED, result.getStatus());
    }
}
