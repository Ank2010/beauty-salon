package com.example.beautysalon.storage;

import com.example.beautysalon.model.Appointment;
import java.util.List;

public interface AppointmentStorage {

    void addAppointment(Appointment appointment);

    Appointment findAppointmentById(Long id);

    boolean removeAppointment(Long id);

    List<Appointment> getAllAppointments();
}
