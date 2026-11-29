
package com.klu.controller;

import com.klu.entity.Payment;
import com.klu.service.PaymentService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${internal.service-key}")
    private String internalServiceKey;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Manual payment registration
    @PostMapping
    public ResponseEntity<Payment> processPayment(
            @RequestBody Payment payment) {

        return ResponseEntity.ok(
                paymentService.processPayment(payment)
        );
    }

    // Automatic payment registration after ride completion
    @PostMapping("/automatic")
    public ResponseEntity<Payment> registerAutomaticPayment(
            @RequestHeader("X-Internal-Service-Key") String serviceKey,
            @RequestParam Long rideId,
            @RequestParam Long passengerId,
            @RequestParam Long driverId,
            @RequestParam double amount) {

        if (!internalServiceKey.equals(serviceKey)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal service key"
            );
        }

        return ResponseEntity.ok(
                paymentService.registerCompletedRidePayment(
                        rideId,
                        passengerId,
                        driverId,
                        amount
                )
        );
    }

    // Get all payments
    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments()
        );
    }

    // Get payment by ID
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPayment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                paymentService.getPayment(id)
        );
    }

    // Get payments by ride ID
    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<Payment>> getPaymentsByRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByRide(rideId)
        );
    }
}
