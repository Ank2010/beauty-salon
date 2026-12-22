package com.example.beautysalon.repository;

import java.time.LocalDate;

import com.example.beautysalon.model.Appointment;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer>, JpaSpecificationExecutor<Appointment> {
    @Override
    @EntityGraph(attributePaths = {"client", "service"})
    List<Appointment> findAll(Specification<Appointment> specification);

    @Override
    @EntityGraph(attributePaths = {"client", "service"})
    List<Appointment> findAll();

    @Override
    @EntityGraph(attributePaths = {"client", "service"})
    Optional<Appointment> findById(Integer id);

    @EntityGraph(attributePaths = {"client", "service", "schedule", "schedule.employee"})
    List<Appointment> findByAppointmentDate(LocalDate appointmentDate);

    @EntityGraph(attributePaths = {"client", "service"})
    List<Appointment> findByClientPhone(String phone);

    @EntityGraph(attributePaths = {"client", "service"})
    List<Appointment> findByScheduleEmployeeEmployeeNumber(
            Integer employeeNumber);
}
