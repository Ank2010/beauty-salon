package com.example.beautysalon.storage;

import com.example.beautysalon.model.Appointment;
import java.util.List;

public interface AppointmentStorage {

    void addAppointment(Appointment appointment);

    Appointment findAppointmentById(Integer id);

    boolean removeAppointment(Integer id);

    List<Appointment> getAllAppointments();
}
