package com.klu.repository;

import com.klu.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByRideId(Long rideId);

    List<Payment> findByPassengerId(Long passengerId);
}