
package com.klu.service;

import com.klu.entity.Payment;
import com.klu.entity.PaymentStatus;
import com.klu.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Manual payment registration
    public Payment processPayment(Payment payment) {

        if (payment.getRideId() == null
                || payment.getPassengerId() == null) {
            throw new RuntimeException(
                    "Ride ID and Passenger ID are required"
            );
        }

        if (payment.getDriverId() == null) {
            throw new RuntimeException(
                    "Driver ID is required"
            );
        }

        if (paymentRepository
                .findFirstByRideIdOrderByIdAsc(payment.getRideId())
                .isPresent()) {
            throw new RuntimeException(
                    "Payment already registered for this ride"
            );
        }

        // Registration only; actual collection is not verified
        payment.setStatus(PaymentStatus.PENDING);

        return paymentRepository.save(payment);
    }

    // Automatic payment registration after ride completion
    @Transactional
    public Payment registerCompletedRidePayment(
            Long rideId,
            Long passengerId,
            Long driverId,
            double amount) {

        if (rideId == null || passengerId == null || driverId == null) {
            throw new RuntimeException(
                    "Ride ID, Passenger ID and Driver ID are required"
            );
        }

        if (amount <= 0) {
            throw new RuntimeException(
                    "Payment amount must be greater than zero"
            );
        }

        return paymentRepository
                .findFirstByRideIdOrderByIdAsc(rideId)
                .orElseGet(() -> {

                    Payment payment = new Payment();

                    payment.setRideId(rideId);
                    payment.setPassengerId(passengerId);
                    payment.setDriverId(driverId);
                    payment.setAmount(amount);
                    payment.setPaymentMethod("UPI");
                    payment.setStatus(PaymentStatus.PENDING);

                    return paymentRepository.save(payment);
                });
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Payment getPayment(Long id) {

        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));
    }

    // Get payments by ride ID
    public List<Payment> getPaymentsByRide(Long rideId) {
        return paymentRepository.findByRideId(rideId);
    }
}
