package com.klu.controller;

import com.klu.entity.Payment;
import com.klu.service.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> processPayment(
            @RequestBody Payment payment) {

        return ResponseEntity.ok(
                paymentService.processPayment(payment)
        );
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPayment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                paymentService.getPayment(id)
        );
    }

    @GetMapping("/ride/{rideId}")
    public ResponseEntity<List<Payment>> getPaymentsByRide(
            @PathVariable Long rideId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByRide(rideId)
        );
    }
}