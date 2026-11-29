
package com.klu.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "PAYMENT-SERVICE")
public interface PaymentClient {

    @PostMapping("/payments/automatic")
    Map<String, Object> registerCompletedRidePayment(

            @RequestHeader("X-Internal-Service-Key")
            String serviceKey,

            @RequestParam("rideId")
            Long rideId,

            @RequestParam("passengerId")
            Long passengerId,

            @RequestParam("driverId")
            Long driverId,

            @RequestParam("amount")
            double amount
    );
}
