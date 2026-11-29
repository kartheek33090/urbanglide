
package com.klu.repository;

import com.klu.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByRideId(Long rideId);

    Optional<Payment> findFirstByRideIdOrderByIdAsc(Long rideId);
}
