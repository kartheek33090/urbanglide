
package com.klu.client;

import com.klu.dto.DriverInternalResponse;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.Map;

@FeignClient(name = "driver-service")
public interface DriverClient {

    // Update driver availability
    @PutMapping("/drivers/{id}/availability")
    Object updateDriverAvailability(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Boolean> request,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String internalKey
    );

    // Find driver using Auth User ID
    @GetMapping("/drivers/internal/by-auth-user/{authUserId}")
    DriverInternalResponse getDriverByAuthUserId(
            @PathVariable("authUserId") Long authUserId,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String internalKey
    );

    // Find driver using Driver Profile ID
    @GetMapping("/drivers/internal/by-profile/{driverId}")
    DriverInternalResponse getDriverByProfileId(
            @PathVariable("driverId") Long driverId,
            @RequestHeader("X-INTERNAL-SERVICE-KEY") String internalKey
    );
}
