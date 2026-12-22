package com.example.beautysalon.repository;

import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.model.ScheduleKey;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScheduleRepository
        extends JpaRepository<Schedule, ScheduleKey> {

    @Override
    @EntityGraph(attributePaths = "employee")
    List<Schedule> findAll();

    @Override
    @EntityGraph(attributePaths = "employee")
    Optional<Schedule> findById(ScheduleKey key);

    @EntityGraph(attributePaths = "employee")
    List<Schedule> findByKeyWorkDate(LocalDate workDate);

    @EntityGraph(attributePaths = "employee")
    List<Schedule> findByEmployeeEmployeeNumber(
            Integer employeeNumber);

}