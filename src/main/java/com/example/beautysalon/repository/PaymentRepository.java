package com.example.beautysalon.repository;



import com.example.beautysalon.model.Payment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    @Override
    @EntityGraph(attributePaths = "appointment")
    List<Payment> findAll();

    @Override
    @EntityGraph(attributePaths = "appointment")
    Optional<Payment> findById(Integer id);

    boolean existsByAppointmentId(Integer appointmentId);

    boolean existsByAppointmentIdAndIdNot(
            Integer appointmentId, Integer id);

    @EntityGraph(attributePaths = "appointment")
    List<Payment> findByAppointmentClientPhone(String phone);
}
